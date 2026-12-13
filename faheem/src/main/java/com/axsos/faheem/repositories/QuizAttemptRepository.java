package com.axsos.faheem.repositories;

import java.util.Optional;
import java.util.List;
import java.time.LocalDateTime;
import java.time.LocalDate;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import com.axsos.faheem.models.QuizAttempt;

public interface QuizAttemptRepository extends CrudRepository<QuizAttempt, Long>{

    Optional<QuizAttempt> findByIdAndStudentId(Long id, Long studentId);

    List<QuizAttempt> findByStudentId(Long studentId);

    // Daily quest: an assessment scored at least minScore between these two times.
    boolean existsByStudentIdAndScoreGreaterThanEqualAndCompletedAtBetween(Long studentId, int minScore,
            LocalDateTime start, LocalDateTime end);
    
    Optional<QuizAttempt> findBySubmissionTokenAndStudentId(String submissionToken, Long studentId);

    @Query("""
            select attempt.subject.id as subjectId, attempt.completedAt as completedAt, attempt.score as score
            from QuizAttempt attempt
            where attempt.student.id = :studentId and attempt.completedAt >= :start and attempt.completedAt < :end
            order by attempt.completedAt
            """)
    List<SubjectScore> schoolYearScores(Long studentId, LocalDateTime start, LocalDateTime end);

    // Completed exams contribute one active day regardless of how many were taken.
    @Query("select distinct cast(attempt.completedAt as LocalDate) from QuizAttempt attempt where attempt.student.id = :studentId")
    List<LocalDate> activeDates(Long studentId);

    interface SubjectScore {
        Long getSubjectId();
        LocalDateTime getCompletedAt();
        int getScore();
    }
    

	// Teacher review: attempts on this teacher's own subjects in one review state, oldest first.
	// OUTSIDE BASICS: "SubjectTeacherId" walks two relations in the method
	// name (attempt.subject.teacher.id), so Spring writes the join for us.
	List<QuizAttempt> findBySubjectTeacherIdAndReviewStatusOrderByCompletedAtAsc(Long teacherId, String reviewStatus);

	// Student Assessments page: their ten newest attempts.
	List<QuizAttempt> findTop10ByStudentIdOrderByCompletedAtDesc(Long studentId);

	// admin overview: the five newest results
	List<QuizAttempt> findTop5ByOrderByCompletedAtDesc();
}
