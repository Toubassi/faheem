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
import jakarta.validation.constraints.Size;

@Entity
@Table(name="learning_path_items")
public class LearningPathItem {

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long id;

	// why this subject was recommended, in plain language
	@Size(max=500, message="Recommendation must be at most 500 characters")
	@Column(length=500)
	private String recommendation;

	@Column(nullable=false)
	private boolean completed = false;

	@Column(nullable=false)
	private int orderNumber;

	// Step 3 of every path hides a gold pack; this remembers it was collected.
	@Column(nullable=false)
	private boolean goldClaimed = false;

	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="learning_path_id", nullable=false)
	private LearningPath learningPath;

	// One step of the path is one subject. Nullable in the database only so
	// the column can be added to old rows (see SubjectMigration).
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="subject_id")
	private Subject subject;

	public LearningPathItem() {}

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }

	public String getRecommendation() { return recommendation; }
	public void setRecommendation(String recommendation) { this.recommendation = recommendation; }

	public boolean isCompleted() { return completed; }
	public void setCompleted(boolean completed) { this.completed = completed; }

	public boolean isGoldClaimed() { return goldClaimed; }
	public void setGoldClaimed(boolean goldClaimed) { this.goldClaimed = goldClaimed; }

	public int getOrderNumber() { return orderNumber; }
	public void setOrderNumber(int orderNumber) { this.orderNumber = orderNumber; }

	public LearningPath getLearningPath() { return learningPath; }
	public void setLearningPath(LearningPath learningPath) { this.learningPath = learningPath; }

	public Subject getSubject() { return subject; }
	public void setSubject(Subject subject) { this.subject = subject; }
}
