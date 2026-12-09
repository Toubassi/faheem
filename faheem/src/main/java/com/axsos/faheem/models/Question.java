package com.axsos.faheem.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Entity
@Table(name="questions")
public class Question {

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long id;

	@NotBlank(message="Question text is required")
	@Size(max=500, message="Question must be at most 500 characters")
	@Column(nullable=false, length=500)
	private String questionText;

	@NotBlank(message="Option A is required")
	@Size(max=200, message="Option A must be at most 200 characters")
	@Column(nullable=false, length=200)
	private String optionA;

	@NotBlank(message="Option B is required")
	@Size(max=200, message="Option B must be at most 200 characters")
	@Column(nullable=false, length=200)
	private String optionB;

	@NotBlank(message="Option C is required")
	@Size(max=200, message="Option C must be at most 200 characters")
	@Column(nullable=false, length=200)
	private String optionC;

	@NotBlank(message="Option D is required")
	@Size(max=200, message="Option D must be at most 200 characters")
	@Column(nullable=false, length=200)
	private String optionD;

	// "A", "B", "C" or "D" - never sent to the browser
	@NotBlank(message="Please mark the correct answer")
	@Pattern(regexp="[ABCD]", message="Correct answer must be A, B, C or D")
	@Column(nullable=false, length=1)
	private String correctAnswer;

	@Size(max=1000, message="Explanation must be at most 1000 characters")
	@Column(length=1000)
	private String explanation;

	@NotNull(message="Please choose a difficulty")
	@Enumerated(EnumType.STRING)
	@Column(nullable=false, length=20)
	private Difficulty difficulty;

	// Store the original source value so existing questions keep their provenance.
	@Column(nullable=false, length=20)
	private String source = QuestionSource.MANUAL.name();

	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="topic_id", nullable=false)
	private Topic topic;

	// the teacher who wrote it - null when source is GEMINI or OPENTDB
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="teacher_id")
	private Teacher teacher;

	public Question() {}

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }

	public String getQuestionText() { return questionText; }
	public void setQuestionText(String questionText) { this.questionText = questionText; }

	public String getOptionA() { return optionA; }
	public void setOptionA(String optionA) { this.optionA = optionA; }

	public String getOptionB() { return optionB; }
	public void setOptionB(String optionB) { this.optionB = optionB; }

	public String getOptionC() { return optionC; }
	public void setOptionC(String optionC) { this.optionC = optionC; }

	public String getOptionD() { return optionD; }
	public void setOptionD(String optionD) { this.optionD = optionD; }

	public String getCorrectAnswer() { return correctAnswer; }
	public void setCorrectAnswer(String correctAnswer) { this.correctAnswer = correctAnswer; }

	public String getExplanation() { return explanation; }
	public void setExplanation(String explanation) { this.explanation = explanation; }

	public Difficulty getDifficulty() { return difficulty; }
	public void setDifficulty(Difficulty difficulty) { this.difficulty = difficulty; }

	public QuestionSource getSource() { return QuestionSource.fromStored(source); }
	public void setSource(QuestionSource source) { this.source = source.name(); }

	public Topic getTopic() { return topic; }
	public void setTopic(Topic topic) { this.topic = topic; }

	public Teacher getTeacher() { return teacher; }
	public void setTeacher(Teacher teacher) { this.teacher = teacher; }
}
