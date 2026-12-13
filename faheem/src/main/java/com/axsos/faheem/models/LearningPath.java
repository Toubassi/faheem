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

/*
 * A learning path a teacher gives one student: an ordered list of SUBJECTS
 * (one LearningPathItem per subject). A teacher has at most one path per
 * student, which they can edit or remove.
 *
 * Paths made before topics were removed were "one subject, a list of topics".
 * They are kept in the table with analysisSource = "TEACHER" (never shown
 * again); SubjectMigration turns them into one SUBJECTS path per teacher.
 */
@Entity
@Table(name="learning_paths")
public class LearningPath {

	// the only kind of path the app creates and shows now
	public static final String SUBJECTS = "SUBJECTS";

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long id;

	@Column(nullable=false)
	private LocalDateTime createdAt;

	@Column(columnDefinition="TEXT")
	private String aiSummary;

	@Column(nullable=false, length=20)
	private String analysisSource;

	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="student_id", nullable=false)
	private Student student;

	// The teacher who made the path. Nullable in the database only so the
	// column can be added to a table that already has rows.
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="teacher_id")
	private Teacher teacher;

	@OneToMany(mappedBy="learningPath", cascade=CascadeType.ALL, orphanRemoval=true)
	@OrderBy("orderNumber ASC")
	private List<LearningPathItem> items = new ArrayList<>();

	public LearningPath() {}

	@PrePersist
	protected void onCreate() {
		if (this.createdAt == null) this.createdAt = LocalDateTime.now();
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
	public Teacher getTeacher() { return teacher; }
	public void setTeacher(Teacher teacher) { this.teacher = teacher; }
	public List<LearningPathItem> getItems() { return items; }
	public void setItems(List<LearningPathItem> items) { this.items = items; }

	// for the JSPs: how many steps are done
	public long getCompletedCount() {
		return items.stream().filter(LearningPathItem::isCompleted).count();
	}
}
