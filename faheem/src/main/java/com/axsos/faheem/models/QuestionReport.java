package com.axsos.faheem.models;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

// A practice question a student thinks is wrong, sent to the teacher to check.
// The question text is copied in, because practice questions can be made
// by the AI and are not always saved in the questions table.
@Entity
@Table(name="question_reports")
public class QuestionReport {

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch=FetchType.LAZY, optional=false)
	@JoinColumn(name="student_id", nullable=false)
	private Student student;

	// nullable in the database only so the column can be added to old rows (see SubjectMigration)
	@ManyToOne(fetch=FetchType.LAZY)
	@JoinColumn(name="subject_id")
	private Subject subject;

	@Column(nullable=false, length=500)
	private String questionText;

	@Column(nullable=false, length=200)
	private String studentAnswer;

	@Column(nullable=false, length=200)
	private String correctAnswer;

	@Column(nullable=false)
	private boolean resolved = false;

	@Column(nullable=false)
	private LocalDateTime createdAt;

	public QuestionReport() {}

	public QuestionReport(Student student, Subject subject, String questionText, String studentAnswer,
			String correctAnswer, LocalDateTime createdAt) {
		this.student = student;
		this.subject = subject;
		this.questionText = cut(questionText, 500);
		this.studentAnswer = cut(studentAnswer, 200);
		this.correctAnswer = cut(correctAnswer, 200);
		this.createdAt = createdAt;
	}

	private static String cut(String text, int max) {
		return text.length() <= max ? text : text.substring(0, max);
	}

	public Long getId() { return id; }
	public Student getStudent() { return student; }
	public Subject getSubject() { return subject; }
	public String getQuestionText() { return questionText; }
	public String getStudentAnswer() { return studentAnswer; }
	public String getCorrectAnswer() { return correctAnswer; }
	public boolean isResolved() { return resolved; }
	public void setResolved(boolean resolved) { this.resolved = resolved; }
	public LocalDateTime getCreatedAt() { return createdAt; }
}
