package com.axsos.faheem.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

@Entity
@Table(name="student_answers")
public class StudentAnswer {

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long id;

	@NotBlank(message="Please choose an answer")
	// A dash records a question that expired before an answer reached the server.
	@Pattern(regexp="[ABCD-]", message="Answer must be A, B, C, D or a timeout")
	@Column(nullable=false, length=1)
	private String selectedAnswer;

	// named "correct", not "isCorrect", so JSTL finds ${answer.correct}
	@Column(nullable=false)
	private boolean correct;

	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="quiz_attempt_id", nullable=false)
	private QuizAttempt quizAttempt;

	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="question_id", nullable=false)
	private Question question;

	public StudentAnswer() {}

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }

	public String getSelectedAnswer() { return selectedAnswer; }
	public void setSelectedAnswer(String selectedAnswer) { this.selectedAnswer = selectedAnswer; }

	public boolean isCorrect() { return correct; }
	public void setCorrect(boolean correct) { this.correct = correct; }

	public QuizAttempt getQuizAttempt() { return quizAttempt; }
	public void setQuizAttempt(QuizAttempt quizAttempt) { this.quizAttempt = quizAttempt; }

	public Question getQuestion() { return question; }
	public void setQuestion(Question question) { this.question = question; }
}
