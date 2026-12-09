package com.axsos.faheem.repositories;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.Lock;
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

	@EntityGraph(attributePaths = {"assignedSubjects", "teacher"})
	Optional<Student> findWithDashboardDetailsById(Long id);

	// Teacher previews render the teacher name and assignments after this query completes.
	@EntityGraph(attributePaths = {"assignedSubjects", "teacher"})
	Optional<Student> findByIdAndTeacherId(Long id, Long teacherId);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select student from Student student where student.id = :id")
	Optional<Student> findLockedById(@Param("id") Long id);

	boolean existsByUsernameAndIdNot(String username, Long id);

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

	boolean existsByUsername(String username);

	// every student belonging to one teacher
	List<Student> findByTeacherId(Long teacherId);
	
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT s FROM Student s WHERE s.username = :username")
	Optional<Student> findByUsernameForUpdate(
	        @Param("username") String username);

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
