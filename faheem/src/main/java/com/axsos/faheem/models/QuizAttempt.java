package com.axsos.faheem.models;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;



@Entity
@Table(name="quiz_attempts")
public class QuizAttempt {

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long id;

	// percentage, 0 to 100, calculated in Java
	@Column(nullable=false)
	private int score;

	@Column(nullable=false)
	private int totalQuestions;

	@Column(nullable=false)
	private int correctAnswers;
	
	@Column(nullable = false)
	private int xpEarned;

	@Column(columnDefinition = "TEXT")
	private String aiAssessment;

	private String analysisSource;

	@Column(nullable=false)
	private LocalDateTime completedAt;

	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="student_id", nullable=false)
	private Student student;

	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="subject_id", nullable=false)
	private Subject subject;

	@OneToMany(mappedBy="quizAttempt", cascade=CascadeType.ALL)
	private List<StudentAnswer> answers = new ArrayList<>();
	
	@Column(unique = true, length = 36)
	private String submissionToken;

	/*
	 * Teacher review. Every new try starts as WAITING; the teacher who owns
	 * the subject then marks it PASSED or RETAKE.
	 *   PASSED  - the XP is given and the learning path step is completed.
	 *   RETAKE  - exactly ONE new try opens for this assessment.
	 * NOT_PASSED was used before Retake existed and is read like RETAKE.
	 * Nullable on purpose: attempts saved before reviews existed stay null,
	 * which means "no review needed", so MySQL can add the column to a table
	 * that already has rows.
	 */
	public static final String WAITING = "WAITING";
	public static final String PASSED = "PASSED";
	public static final String RETAKE = "RETAKE";
	public static final String NOT_PASSED = "NOT_PASSED";

	@Column(length = 20)
	private String reviewStatus;

	// When the teacher marked it; null until then.
	private LocalDateTime reviewedAt;

	// The published assessment this try was for. Null only for very old
	// attempts that SubjectMigration could not match to one assessment.
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="assessment_id")
	private Assessment assessment;

	// 1 for the first try, 2 after the first Retake, and so on. Every try is
	// its own row and is never overwritten. Null for old attempts.
	private Integer attemptNumber;

	// True once the XP of this try was added to the student (only on PASSED).
	// OUTSIDE THE BASICS: @ColumnDefault, same reason as Teacher.disabled -
	// a NOT NULL column added to a table with rows needs a default value.
	@org.hibernate.annotations.ColumnDefault("false")
	@Column(nullable = false)
	private boolean xpAwarded = false;

	public QuizAttempt() {}

	@PrePersist
	protected void onCreate() {
		if (this.completedAt == null) {
			this.completedAt = LocalDateTime.now();
		}
	}

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }

	public int getScore() { return score; }
	public void setScore(int score) { this.score = score; }

	public int getTotalQuestions() { return totalQuestions; }
	public void setTotalQuestions(int totalQuestions) { this.totalQuestions = totalQuestions; }

	public int getCorrectAnswers() { return correctAnswers; }
	public void setCorrectAnswers(int correctAnswers) { this.correctAnswers = correctAnswers; }
	
	
	public int getXpEarned() {
		return xpEarned;
	}

	public void setXpEarned(int xpEarned) {
		this.xpEarned = xpEarned;
	}

	public String getAiAssessment() {
		return aiAssessment;
	}

	public void setAiAssessment(String aiAssessment) {
		this.aiAssessment = aiAssessment;
	}

	public String getAnalysisSource() {
		return analysisSource;
	}

	public void setAnalysisSource(String analysisSource) {
		this.analysisSource = analysisSource;
	}

	// Previously saved generated feedback remains available across provider changes.
	public boolean isGeneratedFeedback() {
		return analysisSource != null && !analysisSource.isBlank() && !"FALLBACK".equals(analysisSource)
				&& aiAssessment != null && !aiAssessment.isBlank();
	}

	public LocalDateTime getCompletedAt() { return completedAt; }
	public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }

	public Student getStudent() { return student; }
	public void setStudent(Student student) { this.student = student; }

	public Subject getSubject() { return subject; }
	public void setSubject(Subject subject) { this.subject = subject; }

	public List<StudentAnswer> getAnswers() { return answers; }
	public void setAnswers(List<StudentAnswer> answers) { this.answers = answers; }

	public String getSubmissionToken() {
		return submissionToken;
	}

	public void setSubmissionToken(String submissionToken) {
		this.submissionToken = submissionToken;
	}

	public String getReviewStatus() { return reviewStatus; }
	public void setReviewStatus(String reviewStatus) { this.reviewStatus = reviewStatus; }

	public LocalDateTime getReviewedAt() { return reviewedAt; }
	public void setReviewedAt(LocalDateTime reviewedAt) { this.reviewedAt = reviewedAt; }

	// Read by the JSPs: ${attempt.waitingForReview}, ${attempt.passed}, ${attempt.retake}
	public boolean isWaitingForReview() { return WAITING.equals(reviewStatus); }
	// The teacher can still decide: waiting, or an old try from before reviews existed.
	public boolean isReviewable() { return reviewStatus == null || WAITING.equals(reviewStatus); }
	public boolean isPassed() { return PASSED.equals(reviewStatus); }
	public boolean isRetake() { return RETAKE.equals(reviewStatus) || NOT_PASSED.equals(reviewStatus); }
	// For the pages: the review state in words, and the day it was sent.
	public String getStatusLabel() {
		if (isPassed()) return "Passed";
		if (isRetake()) return "Retake";
		if (isWaitingForReview()) return "Waiting for review";
		return "Done";
	}
	public java.time.LocalDate getCompletedDay() { return completedAt == null ? null : completedAt.toLocalDate(); }
	// The assessment's title, or the subject for an old try that has no assessment.
	public String getTitle() {
		if (assessment != null) return assessment.getTitle();
		return subject == null ? "Assessment" : subject.getName() + " assessment";
	}
	public Assessment getAssessment() { return assessment; }
	public void setAssessment(Assessment assessment) { this.assessment = assessment; }
	public Integer getAttemptNumber() { return attemptNumber; }
	public void setAttemptNumber(Integer attemptNumber) { this.attemptNumber = attemptNumber; }
	public boolean isXpAwarded() { return xpAwarded; }
	public void setXpAwarded(boolean xpAwarded) { this.xpAwarded = xpAwarded; }
}
