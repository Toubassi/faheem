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
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name="learning_path_items")
public class LearningPathItem {

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long id;

	// why this topic was recommended, in plain language
	@Size(max=500, message="Recommendation must be at most 500 characters")
	@Column(length=500)
	private String recommendation;

	@NotNull(message="Please choose a difficulty")
	@Enumerated(EnumType.STRING)
	@Column(nullable=false, length=20)
	private Difficulty difficulty;

	@Column(nullable=false)
	private boolean completed = false;

	@Column(nullable=false)
	private int orderNumber;

	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="learning_path_id", nullable=false)
	private LearningPath learningPath;

	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="topic_id", nullable=false)
	private Topic topic;

	public LearningPathItem() {}

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }

	public String getRecommendation() { return recommendation; }
	public void setRecommendation(String recommendation) { this.recommendation = recommendation; }

	public Difficulty getDifficulty() { return difficulty; }
	public void setDifficulty(Difficulty difficulty) { this.difficulty = difficulty; }

	public boolean isCompleted() { return completed; }
	public void setCompleted(boolean completed) { this.completed = completed; }

	public int getOrderNumber() { return orderNumber; }
	public void setOrderNumber(int orderNumber) { this.orderNumber = orderNumber; }

	public LearningPath getLearningPath() { return learningPath; }
	public void setLearningPath(LearningPath learningPath) { this.learningPath = learningPath; }

	public Topic getTopic() { return topic; }
	public void setTopic(Topic topic) { this.topic = topic; }
}
