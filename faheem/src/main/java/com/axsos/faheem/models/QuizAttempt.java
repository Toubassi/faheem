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
	
	
}
