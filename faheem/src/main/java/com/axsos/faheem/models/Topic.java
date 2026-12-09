package com.axsos.faheem.models;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;



@Entity
@Table(name="topics")
public class Topic {

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long id;

	@NotBlank(message="Topic name is required")
	@Size(max=100, message="Topic name must be at most 100 characters")
	@Column(nullable=false, length=100)
	private String name;

	@Size(max=500, message="Description must be at most 500 characters")
	@Column(length=500)
	private String description;

	@NotNull(message="Please choose a difficulty")
	@Enumerated(EnumType.STRING)
	@Column(nullable=false, length=20)
	private Difficulty difficulty;

	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="subject_id", nullable=false)
	private Subject subject;

	@OneToMany(mappedBy="topic", cascade=CascadeType.ALL)
	private List<Question> questions = new ArrayList<>();

	public Topic() {}

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }

	public String getName() { return name; }
	public void setName(String name) { this.name = name; }

	public String getDescription() { return description; }
	public void setDescription(String description) { this.description = description; }

	public Difficulty getDifficulty() { return difficulty; }
	public void setDifficulty(Difficulty difficulty) { this.difficulty = difficulty; }

	public Subject getSubject() { return subject; }
	public void setSubject(Subject subject) { this.subject = subject; }

	public List<Question> getQuestions() { return questions; }
	public void setQuestions(List<Question> questions) { this.questions = questions; }
}
