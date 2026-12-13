package com.axsos.faheem.services;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.axsos.faheem.dto.TopicPerformance;
import com.axsos.faheem.models.QuizAttempt;
import com.axsos.faheem.repositories.QuizAttemptRepository;

/*
 * Teacher review of every assessment.
 *
 * 1. A student submits: the attempt is saved as WAITING
 *    (AssessmentSubmissionService) and the student sees an orange
 *    "Waiting for review" note.
 * 2. The teacher who owns the subject marks it Passed or Not passed on the
 *    teacher dashboard.
 * 3. Passed: every learning path step whose topic scored PASS_MARK (80%) or
 *    more in this attempt is marked complete. Not passed: nothing changes.
 *
 * Steps are completed only after the teacher passes the attempt, never at
 * submission, so a "Not passed" never has to undo a step (or a gold pack
 * the student opened in between).
 */
@Service
public class AssessmentReviewService {
	public static final int PASS_MARK = 80;

	private final QuizAttemptRepository attempts;
	private final AssessmentResultService results;
	private final StudentLearningPathService learningPaths;
	private final Clock clock;

	public AssessmentReviewService(QuizAttemptRepository attempts, AssessmentResultService results,
			StudentLearningPathService learningPaths, Clock clock) {
		this.attempts = attempts;
		this.results = results;
		this.learningPaths = learningPaths;
		this.clock = clock;
	}

	// One row on the teacher's "Assessments to review" panel: the attempt and
	// the names of the topics that scored 80%+ (the steps a pass completes).
	// OUTSIDE BASICS: a Java record (a small read-only class: fields, a
	// constructor and getters written for you). The JSP reads it with
	// ${row.attempt()} because record getters have no "get" prefix.
	public record ReviewRow(QuizAttempt attempt, List<String> strongTopics) {}

	// OUTSIDE BASICS: stream().map(...).toList() builds the list in one line
	// (a for loop adding to a new ArrayList does the same).
	@Transactional(readOnly = true)
	public List<ReviewRow> waitingForTeacher(Long teacherId) {
		return attempts.findBySubjectTeacherIdAndReviewStatusOrderByCompletedAtAsc(teacherId, QuizAttempt.WAITING)
				.stream()
				.map(attempt -> new ReviewRow(attempt, strongTopics(attempt).stream()
						.map(TopicPerformance::getTopicName).toList()))
				.toList();
	}

	// Saves the teacher's decision. Returns how many learning path steps it completed.
	@Transactional
	public int review(Long teacherId, Long attemptId, boolean passed) {
		QuizAttempt attempt = attempts.findById(attemptId)
				.filter(item -> item.getSubject().getTeacher().getId().equals(teacherId))
				.filter(QuizAttempt::isWaitingForReview)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Assessment to review not found."));
		attempt.setReviewStatus(passed ? QuizAttempt.PASSED : QuizAttempt.NOT_PASSED);
		// OUTSIDE BASICS: the shared Clock bean (ClassroomTimeConfig) instead of
		// LocalDateTime.now(), so every timestamp uses the same classroom time zone.
		attempt.setReviewedAt(LocalDateTime.now(clock));
		attempts.save(attempt);
		if (!passed) return 0;
		Set<Long> topicIds = strongTopics(attempt).stream()
				.map(TopicPerformance::getTopicId).collect(Collectors.toSet());
		return learningPaths.completeSteps(attempt.getStudent().getId(), attempt.getSubject().getId(), topicIds);
	}

	// The student's Assessments page: newest attempts with their review state.
	public List<QuizAttempt> recentForStudent(Long studentId) {
		return attempts.findTop10ByStudentIdOrderByCompletedAtDesc(studentId);
	}

	// Topics in this attempt scored at PASS_MARK or more. A manual assessment
	// covers one topic, so there it is simply the overall score.
	private List<TopicPerformance> strongTopics(QuizAttempt attempt) {
		return results.getTopicPerformance(results.getAnswers(attempt)).stream()
				.filter(topic -> topic.getPercentage() >= PASS_MARK).toList();
	}
}
