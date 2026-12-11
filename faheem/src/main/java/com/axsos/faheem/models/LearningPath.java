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
import jakarta.persistence.OrderBy;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;



@Entity
@Table(name="learning_paths")
public class LearningPath {

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long id;

	@Column(nullable=false)
	private LocalDateTime createdAt;

	// the validated analysis, stored so the results page never calls the AI twice
	@Column(columnDefinition="TEXT")
	private String aiSummary;

	// New paths are assigned by the teacher. Legacy sources remain stored.
	@Column(nullable=false, length=20)
	private String analysisSource;

	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="student_id", nullable=false)
	private Student student;

	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="subject_id", nullable=false)
	private Subject subject;

	@OneToMany(mappedBy="learningPath", cascade=CascadeType.ALL, orphanRemoval=true)
	@OrderBy("orderNumber ASC")
	private List<LearningPathItem> items = new ArrayList<>();

	public LearningPath() {}

	@PrePersist
	protected void onCreate() {
		this.createdAt = LocalDateTime.now();
	}

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }

	public LocalDateTime getCreatedAt() { return createdAt; }
	public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

	public String getAiSummary() { return aiSummary; }
	public void setAiSummary(String aiSummary) { this.aiSummary = aiSummary; }

	public String getAnalysisSource() { return analysisSource; }
	public void setAnalysisSource(String analysisSource) { this.analysisSource = analysisSource; }

	public Student getStudent() { return student; }
	public void setStudent(Student student) { this.student = student; }

	public Subject getSubject() { return subject; }
	public void setSubject(Subject subject) { this.subject = subject; }

	public List<LearningPathItem> getItems() { return items; }
	public void setItems(List<LearningPathItem> items) { this.items = items; }
}
