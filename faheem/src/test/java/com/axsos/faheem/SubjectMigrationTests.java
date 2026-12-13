package com.axsos.faheem;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import com.axsos.faheem.config.SubjectMigration;
import com.axsos.faheem.repositories.StudentRepository;
import com.axsos.faheem.repositories.SubjectRepository;
import com.axsos.faheem.repositories.TeacherRepository;
import com.axsos.faheem.services.AssessmentReviewService;
import com.axsos.faheem.services.StudentAssessmentService;
import com.axsos.faheem.services.TeacherAssessmentService;
import com.axsos.faheem.services.TeacherAssessmentService.DraftQuestion;

/*
 * The old database had topics, and progress per topic. The migration must
 * turn that into progress per subject without losing anything, and running
 * it a second time must change nothing.
 */
class SubjectMigrationTests extends FaheemTestSupport {

	@Autowired JdbcTemplate jdbc;
	@Autowired SubjectMigration migration;
	@Autowired StudentRepository studentRepo;
	@Autowired TeacherRepository teacherRepo;
	@Autowired SubjectRepository subjectRepo;
	@Autowired TeacherAssessmentService teacherAssessmentService;
	@Autowired StudentAssessmentService studentAssessmentService;
	@Autowired AssessmentReviewService reviewService;

	@Test
	void topicProgressBecomesSubjectProgressOnce() {
		Long omar = studentRepo.findByUsername("omar").orElseThrow().getId();
		Long sara = teacherRepo.findByEmail("sara@faheem.test").orElseThrow().getId();
		Long chemistry = subjectRepo.findByTeacherIdOrderByNameAsc(sara).get(0).getId();

		// The old tables, as they look in a database from before this change.
		jdbc.execute("create table if not exists topics (id bigint primary key, subject_id bigint, name varchar(100))");
		jdbc.execute("create table if not exists student_progress (id bigint auto_increment primary key, student_id bigint,"
				+ " topic_id bigint not null, mastery_percentage int, completed_activities int)");
		jdbc.update("insert into topics (id, subject_id, name) values (901, ?, 'Atoms'), (902, ?, 'Reactions')", chemistry, chemistry);
		jdbc.update("insert into student_progress (student_id, topic_id, mastery_percentage, completed_activities)"
				+ " values (?, 901, 40, 2), (?, 902, 80, 6)", omar, omar);
		jdbc.update("delete from subject_progress where student_id = ? and subject_id = ?", omar, chemistry);

		migration.migrate();
		migration.migrate();   // a second start must not copy again

		var rows = jdbc.queryForList("select mastery_percentage, completed_activities from subject_progress"
				+ " where student_id = ? and subject_id = ?", omar, chemistry);
		assertEquals(1, rows.size());
		// weighted by activities: (40*2 + 80*6) / 8 = 70
		assertEquals(70, ((Number) rows.get(0).get("MASTERY_PERCENTAGE")).intValue());
		assertEquals(8, ((Number) rows.get(0).get("COMPLETED_ACTIVITIES")).intValue());
		// nothing old was dropped
		assertEquals(2, jdbc.queryForObject("select count(*) from student_progress", Integer.class));
	}

	@Test
	void anOldTryThatAlreadyGaveXpIsNotPaidTwice() {
		Long bashar = teacherRepo.findByEmail("teacher@faheem.test").orElseThrow().getId();
		Long lina = studentRepo.findByUsername("lina").orElseThrow().getId();
		Long english = subjectRepo.findByTeacherIdOrderByNameAsc(bashar).stream()
				.filter(subject -> subject.getName().equals("English")).findFirst().orElseThrow().getId();
		var assessment = teacherAssessmentService.createManual(bashar, english, "Old style try",
				List.of(new DraftQuestion("Pick A", "a", "b", "c", "d", "A", "")));
		var attempt = studentAssessmentService.submit(lina, assessment.getId(), "old-style-" + System.nanoTime(),
				Map.of("answer_" + assessment.getQuestions().get(0).getId(), "A"));

		// Make it look like a row from the old app: no attempt number yet.
		jdbc.update("update quiz_attempts set attempt_number = null, xp_awarded = false where id = ?", attempt.getId());
		migration.migrate();

		var row = jdbc.queryForMap("select attempt_number, xp_awarded from quiz_attempts where id = ?", attempt.getId());
		assertEquals(1, ((Number) row.get("ATTEMPT_NUMBER")).intValue());
		assertTrue((Boolean) row.get("XP_AWARDED"));
		int xpBefore = studentRepo.findById(lina).orElseThrow().getTotalXp();
		reviewService.review(bashar, attempt.getId(), true);
		assertEquals(xpBefore, studentRepo.findById(lina).orElseThrow().getTotalXp());
	}
}
