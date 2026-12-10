package com.axsos.faheem.repositories;

import java.time.LocalDateTime;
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

	@EntityGraph(attributePaths = {"assignedSubjects", "teachers"})
	Optional<Student> findWithDashboardDetailsById(Long id);

	// Teacher previews render the teacher name and assignments after this query completes.
	@EntityGraph(attributePaths = {"assignedSubjects", "teacher"})
	Optional<Student> findByIdAndTeacherId(Long id, Long teacherId);
	// the student plus their subjects and teachers, for the details page
	@EntityGraph(attributePaths = {"assignedSubjects", "teachers"})
	Optional<Student> findWithSubjectsAndTeachersById(Long id);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select student from Student student where student.id = :id")
	Optional<Student> findLockedById(@Param("id") Long id);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT s FROM Student s WHERE s.username = :username")
	Optional<Student> findByUsernameForUpdate(@Param("username") String username);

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
}
