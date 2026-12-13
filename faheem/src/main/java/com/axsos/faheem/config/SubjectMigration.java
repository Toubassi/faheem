package com.axsos.faheem.config;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/*
 * One-time move from Topics to Subjects, run on every start (it is safe to
 * run again: every step only touches rows that were not moved yet).
 *
 * NOTHING IS DROPPED. The old `topics` and `student_progress` tables and the
 * old topic_id columns stay in MySQL, so nothing can be lost. After checking
 * the app, they can be dropped by hand (see the final report).
 *
 * What it does:
 * 1. Old NOT NULL topic_id / subject_id columns are made nullable, because
 *    the app no longer fills them (same idea as LegacySchemaMigration).
 * 2. questions, question_reports and tutor_turns get their new subject_id
 *    from their topic's subject.
 * 3. Topic progress rows are averaged into one row per subject in the new
 *    subject_progress table.
 * 4. Old learning paths (one subject, a list of topics) become one new path
 *    per teacher whose steps are subjects. The old rows are kept.
 * 5. Old assessment attempts are marked "XP already given" (the old app
 *    gave XP on submit), linked to their assessment (when all their
 *    answers belong to one assessment) and numbered 1, 2, 3...
 *
 * OUTSIDE THE BASICS:
 * - ApplicationRunner: Spring calls run() once after startup (like DataSeeder).
 *   @Order(1) runs it after LegacySchemaMigration (@Order(0)) and before the
 *   seeders. Hibernate has already added the new columns by then.
 * - JdbcTemplate: plain SQL, because the old tables and columns are no longer
 *   mapped to any Java class.
 * - DatabaseMetaData: asks the database which tables and columns exist.
 */
@Component
@Order(1)
public class SubjectMigration implements ApplicationRunner {

	private final JdbcTemplate jdbc;

	public SubjectMigration(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	@Override
	public void run(ApplicationArguments args) {
		try {
			migrate();
		} catch (RuntimeException exception) {
			// The app still starts; the message says what to look at.
			System.out.println("[SubjectMigration] stopped early, nothing was dropped: " + exception.getMessage());
		}
	}

	public void migrate() {
		boolean mysql = Boolean.TRUE.equals(jdbc.execute((ConnectionCallback<Boolean>) connection ->
				connection.getMetaData().getDatabaseProductName().equals("MySQL")));

		// 1. allow NULL in columns the app no longer fills
		allowNull(mysql, "questions", "topic_id");
		allowNull(mysql, "learning_path_items", "topic_id");
		allowNull(mysql, "learning_paths", "subject_id");
		allowNull(mysql, "question_reports", "topic_id");
		allowNull(mysql, "tutor_turns", "topic_id");

		if (hasColumn("topics", "subject_id")) {
			// 2. topic -> subject on the rows that point at a topic
			for (String table : List.of("questions", "question_reports", "tutor_turns")) {
				if (hasColumn(table, "topic_id") && hasColumn(table, "subject_id")) {
					int moved = jdbc.update("update " + table + " set subject_id = "
							+ "(select topics.subject_id from topics where topics.id = " + table + ".topic_id) "
							+ "where subject_id is null and topic_id is not null");
					if (moved > 0) log(moved + " " + table + " rows linked to their subject");
				}
			}
			// 3. topic progress -> subject progress (weighted by activities)
			if (hasColumn("student_progress", "topic_id") && hasColumn("subject_progress", "subject_id")) {
				int copied = jdbc.update("""
						insert into subject_progress (student_id, subject_id, mastery_percentage, completed_activities)
						select progress.student_id, topics.subject_id,
						       round(sum(progress.mastery_percentage * greatest(progress.completed_activities, 1))
						             / sum(greatest(progress.completed_activities, 1))),
						       sum(progress.completed_activities)
						from student_progress progress join topics on topics.id = progress.topic_id
						where not exists (select 1 from subject_progress done
						                  where done.student_id = progress.student_id and done.subject_id = topics.subject_id)
						group by progress.student_id, topics.subject_id
						""");
				if (copied > 0) log(copied + " subject progress rows made from topic progress");
			}
		}

		// 4. old topic learning paths -> subject learning paths
		if (hasColumn("learning_paths", "subject_id") && hasColumn("learning_paths", "teacher_id")
				&& hasColumn("learning_path_items", "subject_id")) {
			migrateLearningPaths();
		}

		// 5. link old attempts to their assessment and number every try
		if (hasColumn("quiz_attempts", "assessment_id")) {
			// The old app added the XP when the student sent the try. A try made
			// before this change has no attempt_number yet (new tries always get
			// one), so it is marked "XP already given": a teacher passing it now
			// must not add the same XP a second time.
			if (hasColumn("quiz_attempts", "xp_awarded") && hasColumn("quiz_attempts", "attempt_number")) {
				int paid = jdbc.update("update quiz_attempts set xp_awarded = true where attempt_number is null and xp_awarded = false");
				if (paid > 0) log(paid + " old attempts marked as XP already given");
			}
			int linked = jdbc.update("""
					update quiz_attempts set assessment_id = (
					    select min(link.assessment_id) from student_answers answer
					    join assessment_questions link on link.question_id = answer.question_id
					    where answer.quiz_attempt_id = quiz_attempts.id)
					where assessment_id is null
					  and (select count(distinct link.assessment_id) from student_answers answer
					       join assessment_questions link on link.question_id = answer.question_id
					       where answer.quiz_attempt_id = quiz_attempts.id) = 1
					""");
			if (linked > 0) log(linked + " old attempts linked to their assessment");
			numberAttempts();
		}
	}

	private void migrateLearningPaths() {
		var legacy = jdbc.queryForList("""
				select path.id, path.student_id, path.subject_id, path.created_at, subject.teacher_id
				from learning_paths path join subjects subject on subject.id = path.subject_id
				where path.analysis_source = 'TEACHER'
				order by path.created_at, path.id
				""");
		// (student, teacher) -> that student's old paths from that teacher
		Map<String, List<Map<String, Object>>> groups = new LinkedHashMap<>();
		for (var row : legacy) {
			groups.computeIfAbsent(row.get("student_id") + ":" + row.get("teacher_id"), key -> new ArrayList<>()).add(row);
		}
		int made = 0;
		for (var group : groups.values()) {
			Object studentId = group.getFirst().get("student_id");
			Object teacherId = group.getFirst().get("teacher_id");
			Integer existing = jdbc.queryForObject("select count(*) from learning_paths where student_id = ? "
					+ "and teacher_id = ? and analysis_source = 'SUBJECTS'", Integer.class, studentId, teacherId);
			if (existing != null && existing > 0) continue;
			jdbc.update("insert into learning_paths (created_at, ai_summary, analysis_source, student_id, teacher_id) "
					+ "values (?, ?, 'SUBJECTS', ?, ?)", group.getFirst().get("created_at"),
					"Follow the subjects in the order your teacher chose.", studentId, teacherId);
			Long pathId = jdbc.queryForObject("select max(id) from learning_paths where student_id = ? and teacher_id = ? "
					+ "and analysis_source = 'SUBJECTS'", Long.class, studentId, teacherId);
			int order = 1;
			for (var old : group) {
				Long oldId = ((Number) old.get("id")).longValue();
				Integer steps = jdbc.queryForObject("select count(*) from learning_path_items where learning_path_id = ?",
						Integer.class, oldId);
				Integer done = jdbc.queryForObject("select count(*) from learning_path_items where learning_path_id = ? "
						+ "and completed = true", Integer.class, oldId);
				Integer gold = jdbc.queryForObject("select count(*) from learning_path_items where learning_path_id = ? "
						+ "and gold_claimed = true", Integer.class, oldId);
				boolean completed = steps != null && steps > 0 && steps.equals(done);
				jdbc.update("insert into learning_path_items (completed, order_number, gold_claimed, learning_path_id, subject_id) "
						+ "values (?, ?, ?, ?, ?)", completed, order++, gold != null && gold > 0, pathId, old.get("subject_id"));
			}
			made++;
		}
		if (made > 0) log(made + " learning paths rebuilt with subjects (old topic paths kept)");
	}

	private void numberAttempts() {
		var rows = jdbc.queryForList("""
				select id, student_id, assessment_id from quiz_attempts
				where assessment_id is not null
				order by student_id, assessment_id, completed_at, id
				""");
		String last = "";
		int number = 0;
		int changed = 0;
		for (var row : rows) {
			String key = row.get("student_id") + ":" + row.get("assessment_id");
			number = key.equals(last) ? number + 1 : 1;
			last = key;
			changed += jdbc.update("update quiz_attempts set attempt_number = ? where id = ? and attempt_number is null",
					number, row.get("id"));
		}
		if (changed > 0) log(changed + " old attempts numbered");
	}

	private void allowNull(boolean mysql, String table, String column) {
		jdbc.execute((ConnectionCallback<Void>) connection -> {
			String required = nullable(connection, table, column);
			if ("NO".equals(required)) {
				try (var statement = connection.createStatement()) {
					statement.executeUpdate(mysql
							? "ALTER TABLE " + table + " MODIFY COLUMN " + column + " BIGINT NULL"
							: "ALTER TABLE " + table + " ALTER COLUMN " + column + " SET NULL");
				}
				log(table + "." + column + " now allows NULL");
			}
			return null;
		});
	}

	private boolean hasColumn(String table, String column) {
		return Boolean.TRUE.equals(jdbc.execute((ConnectionCallback<Boolean>) connection ->
				nullable(connection, table, column) != null));
	}

	// "YES", "NO", or null when the column does not exist. MySQL keeps names
	// in lower case and H2 (the tests) in upper case, so both are tried.
	private static String nullable(Connection connection, String table, String column) throws SQLException {
		DatabaseMetaData meta = connection.getMetaData();
		for (String[] names : new String[][] {{table, column}, {table.toUpperCase(), column.toUpperCase()}}) {
			try (var columns = meta.getColumns(connection.getCatalog(), null, names[0], names[1])) {
				if (columns.next()) return columns.getString("IS_NULLABLE");
			}
		}
		return null;
	}

	private static void log(String line) {
		System.out.println("[SubjectMigration] " + line);
	}
}
