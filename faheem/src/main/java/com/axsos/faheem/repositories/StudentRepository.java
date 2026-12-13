package com.axsos.faheem.repositories;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.axsos.faheem.models.Student;

import jakarta.persistence.LockModeType;

@Repository
public interface StudentRepository extends CrudRepository<Student, Long> {

	Optional<Student> findByUsername(String username);

	boolean existsByUsername(String username);

	boolean existsByUsernameAndIdNot(String username, Long id);

	/*
	 * The students one teacher teaches.
	 *
	 * Note the plural: "Teachers" matches the field name on Student,
	 * which is now a LIST. Spring reads findByTeachersId as "join the
	 * teachers collection, match on its id" and builds the join through
	 * student_teachers for us.
	 */
	List<Student> findByTeachersIdOrderByFirstNameAsc(Long teacherId);

	/*
	 * Everyone this teacher does NOT teach - the "Other students" list.
	 *
	 * This cannot be a derived method name. findByTeachersIdNot would mean
	 * "has at least one teacher who is not this one", which still matches
	 * a student of mine who also has a second teacher. We need "has NO
	 * link to this teacher", which is what NOT EXISTS says.
	 */
	@Query("""
			select student from Student student
			where not exists (
			    select teacher from student.teachers teacher
			    where teacher.id = :teacherId
			)
			order by lower(student.firstName), student.id
			""")
	List<Student> findNotTaughtBy(@Param("teacherId") Long teacherId);

	/*
	 * ONE collection per fetch. Hibernate throws MultipleBagFetchException if
	 * an @EntityGraph names two List-typed associations, because a single SQL
	 * join cannot keep two unordered lists apart - the rows multiply and it
	 * can no longer tell which row belongs to which list.
	 *
	 * Student.assignedSubjects and Student.teachers are both Lists, so only
	 * one of them may appear here. The dashboard never reads the teachers.
	 */
	@EntityGraph(attributePaths = {"assignedSubjects"})
	Optional<Student> findWithDashboardDetailsById(Long id);

	/*
	 * The student plus their subjects, for the details page. Their teachers
	 * are fetched separately by TeacherRepository.findByStudentsId... for the
	 * MultipleBagFetchException reason explained above.
	 */
	@EntityGraph(attributePaths = {"assignedSubjects"})
	Optional<Student> findWithSubjectsById(Long id);

	@EntityGraph(attributePaths = "assignedSubjects")
	Optional<Student> findWithSubjectsByIdAndTeachersId(Long id, Long teacherId);

	@Query("""
			select student.id as id, student.firstName as firstName, student.lastName as lastName,
			       student.username as username, attempt.score as score, attempt.completedAt as completedAt,
			       coalesce(resultSubject.displayName, resultSubject.name) as subjectName,
			       student.totalXp as totalXp,
			       (select count(practice) from PracticeActivity practice where practice.student = student)
			       + (select count(exam) from QuizAttempt exam where exam.student = student) as activityCount
			from Student student
			join student.teachers teacher
			left join QuizAttempt attempt on attempt.student = student
			    and (:subjectId is null or attempt.subject.id = :subjectId)
			left join attempt.subject resultSubject
			where teacher.id = :teacherId
			  and (:search = '' or locate(:search, lower(concat(student.firstName, ' ', student.lastName))) > 0
			       or locate(:search, lower(student.username)) > 0)
			  and (:subjectId is null or exists (
			      select 1 from student.assignedSubjects assigned where assigned.id = :subjectId
			  ))
			  and not exists (
			      select 1 from QuizAttempt newer where newer.student = student
			        and (:subjectId is null or newer.subject.id = :subjectId)
			        and (newer.completedAt > attempt.completedAt
			             or (newer.completedAt = attempt.completedAt and newer.id > attempt.id))
			  )
			order by lower(student.firstName), lower(student.lastName), student.id
			""")
	List<TeacherDashboardStudent> findTeacherDashboardRoster(Long teacherId, String search, Long subjectId);

	@Query("""
			select student.id as id, student.firstName as firstName, student.lastName as lastName,
			       student.totalXp as totalXp,
			       (select count(practice) from PracticeActivity practice where practice.student = student)
			       + (select count(attempt) from QuizAttempt attempt where attempt.student = student) as activityCount
			from Student student join student.teachers teacher
			where teacher.id = :teacherId
			order by totalXp desc, activityCount desc, student.id
			""")
	List<TopRosterStudent> findTopRosterStudents(Long teacherId, Pageable page);

	// Leaderboard: every student who shares at least one teacher with this student
	// (the student included, if they have a teacher).
	@Query("""
			select distinct classmate from Student classmate join classmate.teachers teacher
			where teacher.id in (select myTeacher.id from Student me join me.teachers myTeacher where me.id = :studentId)
			""")
	List<Student> findClassmates(Long studentId);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select student from Student student where student.id = :id")
	Optional<Student> findLockedById(@Param("id") Long id);

	@Query("""
			select day from Student student join student.challengeDays day where student.id = :studentId
			union select student.dailyChallengeDate from Student student
			where student.id = :studentId and student.dailyChallengeDate is not null
			""")
	List<LocalDate> challengeDates(Long studentId);

	@Query("""
			select subject.id as subjectId, coalesce(subject.displayName, subject.name) as subjectName, topic.name as name,
			       topic.id as topicId, topic.description as description, max(progress.masteryPercentage) as mastery
			from Student student
			join student.assignedSubjects subject
			join subject.topics topic
			left join StudentProgress progress on progress.student = student and progress.topic = topic
			where student.id = :studentId
			group by subject.id, subject.displayName, subject.name, topic.id, topic.name, topic.description
			order by lower(topic.name), topic.id
			""")
	List<DashboardTopic> findDashboardTopics(@Param("studentId") Long studentId);

	@Query("""
			select coalesce(attempt.subject.displayName, attempt.subject.name) as subjectName,
			       attempt.score as score, attempt.completedAt as completedAt
			from QuizAttempt attempt
			where attempt.student.id = :studentId
			order by attempt.completedAt desc, attempt.id desc
			""")
	List<DashboardQuiz> findRecentQuizzes(@Param("studentId") Long studentId, Pageable page);

	interface DashboardTopic {
		Long getSubjectId();
		Long getTopicId();
		String getSubjectName();
		String getName();
		String getDescription();
		Integer getMastery();
	}

	interface DashboardQuiz {
		String getSubjectName();
		int getScore();
		LocalDateTime getCompletedAt();
	}

	interface TeacherDashboardStudent {
		Long getId();
		String getFirstName();
		String getLastName();
		String getUsername();
		Integer getScore();
		LocalDateTime getCompletedAt();
		String getSubjectName();
		int getTotalXp();
		long getActivityCount();
	}

	interface TopRosterStudent {
		Long getId();
		String getFirstName();
		String getLastName();
		int getTotalXp();
		long getActivityCount();
	}

	// admin overview: the five newest student accounts
	List<Student> findTop5ByOrderByCreatedAtDesc();

	/*
	 * admin Students page: every student with their teachers and the
	 * teachers' schools, A-Z. Only ONE list in the graph (teachers; a
	 * teacher's school is a single value, not a list), for the
	 * MultipleBagFetchException reason explained above.
	 */
	@EntityGraph(attributePaths = {"teachers", "teachers.school"})
	List<Student> findAllByOrderByFirstNameAscLastNameAsc();
}
