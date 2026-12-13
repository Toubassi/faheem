package com.axsos.faheem.repositories;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import com.axsos.faheem.models.QuizAttempt;

public interface QuizAttemptRepository extends CrudRepository<QuizAttempt, Long> {

    Optional<QuizAttempt> findByIdAndStudentId(Long id, Long studentId);

    List<QuizAttempt> findByStudentId(Long studentId);

    // every try, newest first (student Assessments page, teacher history)
    List<QuizAttempt> findByStudentIdOrderByCompletedAtDescIdDesc(Long studentId);

    // every try of one assessment by one student, first try first
    List<QuizAttempt> findByStudentIdAndAssessmentIdOrderByCompletedAtAscIdAsc(Long studentId, Long assessmentId);

    // has anyone sat this assessment? (then it can no longer be edited or deleted)
    boolean existsByAssessmentId(Long assessmentId);

    // Daily quest: an assessment scored at least minScore between these two times.
    boolean existsByStudentIdAndScoreGreaterThanEqualAndCompletedAtBetween(Long studentId, int minScore,
            LocalDateTime start, LocalDateTime end);

    // the same submit form sent twice finds the try it already made
    Optional<QuizAttempt> findBySubmissionTokenAndStudentId(String submissionToken, Long studentId);

    // a learning path step is done once the student passed something in its subject
    boolean existsByStudentIdAndSubjectIdAndReviewStatus(Long studentId, Long subjectId, String reviewStatus);

    // OUTSIDE THE BASICS: an interface projection (SubjectScore below) - the
    // query fills only these three values instead of whole QuizAttempt rows.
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

	// Teacher review: tries on this teacher's own subjects in one review state, oldest first.
	// OUTSIDE BASICS: "SubjectTeacherId" walks two relations in the method
	// name (attempt.subject.teacher.id), so Spring writes the join for us.
	List<QuizAttempt> findBySubjectTeacherIdAndReviewStatusOrderByCompletedAtAsc(Long teacherId, String reviewStatus);

	// A student's tries on this teacher's subjects, newest first.
	List<QuizAttempt> findByStudentIdAndSubjectTeacherIdOrderByCompletedAtDescIdDesc(Long studentId, Long teacherId);

	// admin overview: the five newest results
	List<QuizAttempt> findTop5ByOrderByCompletedAtDesc();
}
