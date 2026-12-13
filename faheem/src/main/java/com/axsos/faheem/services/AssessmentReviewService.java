package com.axsos.faheem.services;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.axsos.faheem.models.QuizAttempt;
import com.axsos.faheem.models.Student;
import com.axsos.faheem.repositories.QuizAttemptRepository;
import com.axsos.faheem.repositories.StudentAnswerRepository;
import com.axsos.faheem.repositories.StudentRepository;

/*
 * Teacher review of every assessment try.
 *
 * 1. A student submits: the try is saved as WAITING (StudentAssessmentService)
 *    and the student sees an orange "Waiting for review" label.
 * 2. The teacher who owns the subject opens the try and marks it:
 *    - Passed: the try's XP is added to the student (once) and every
 *      learning path step for that subject is completed.
 *    - Retake: nothing is given; exactly one new try opens for the student.
 * Only a WAITING try can be marked, so a decision is never made twice.
 */
@Service
public class AssessmentReviewService {

	private final QuizAttemptRepository quizAttemptRepo;
	private final StudentAnswerRepository studentAnswerRepo;
	private final StudentRepository studentRepo;
	private final LearningPathService learningPathService;
	private final Clock clock;

	public AssessmentReviewService(QuizAttemptRepository quizAttemptRepo, StudentAnswerRepository studentAnswerRepo,
			StudentRepository studentRepo, LearningPathService learningPathService, Clock clock) {
		this.quizAttemptRepo = quizAttemptRepo;
		this.studentAnswerRepo = studentAnswerRepo;
		this.studentRepo = studentRepo;
		this.learningPathService = learningPathService;
		this.clock = clock;
	}

	// The "Assessments to review" list: tries on this teacher's subjects, oldest first.
	public List<QuizAttempt> waitingForTeacher(Long teacherId) {
		return quizAttemptRepo.findBySubjectTeacherIdAndReviewStatusOrderByCompletedAtAsc(teacherId, QuizAttempt.WAITING);
	}

	// One try, only if it is on one of this teacher's subjects AND the student is theirs.
	public QuizAttempt attemptForTeacher(Long teacherId, Long attemptId) {
		return quizAttemptRepo.findById(attemptId)
				.filter(attempt -> attempt.getSubject().getTeacher().getId().equals(teacherId))
				.filter(attempt -> attempt.getStudent().isTaughtBy(teacherId))
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Assessment try not found."));
	}

	// Every try of the same assessment by the same student, first try first.
	public List<QuizAttempt> triesOfSameAssessment(QuizAttempt attempt) {
		if (attempt.getAssessment() == null) return List.of(attempt);
		return quizAttemptRepo.findByStudentIdAndAssessmentIdOrderByCompletedAtAscIdAsc(
				attempt.getStudent().getId(), attempt.getAssessment().getId());
	}

	public List<com.axsos.faheem.models.StudentAnswer> answersOf(QuizAttempt attempt) {
		return studentAnswerRepo.findByQuizAttemptId(attempt.getId());
	}

	/*
	 * Saves the teacher's decision: passed = true for Passed, false for Retake.
	 * Returns how many learning path steps a pass completed.
	 */
	@Transactional
	public int review(Long teacherId, Long attemptId, boolean passed) {
		QuizAttempt attempt = attemptForTeacher(teacherId, attemptId);
		if (!attempt.isReviewable()) {
			throw new IllegalStateException("This try was already reviewed.");
		}
		// Lock the student so the XP cannot be added twice by two clicks.
		Student student = studentRepo.findLockedById(attempt.getStudent().getId())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student account not found."));
		attempt.setReviewStatus(passed ? QuizAttempt.PASSED : QuizAttempt.RETAKE);
		// OUTSIDE BASICS: the shared Clock bean (ClassroomTimeConfig) instead of
		// LocalDateTime.now(), so every timestamp uses the same classroom time zone.
		attempt.setReviewedAt(LocalDateTime.now(clock));
		if (!passed) {
			quizAttemptRepo.save(attempt);
			return 0;
		}
		if (!attempt.isXpAwarded()) {
			student.addXp(attempt.getXpEarned(), LocalDate.now(clock));
			attempt.setXpAwarded(true);
		}
		quizAttemptRepo.save(attempt);
		return learningPathService.completeSteps(student.getId(), attempt.getSubject().getId());
	}
}
