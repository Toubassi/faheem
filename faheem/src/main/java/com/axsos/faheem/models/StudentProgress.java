package com.axsos.faheem.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(
	name="student_progress",
	uniqueConstraints=@UniqueConstraint(columnNames={"student_id","topic_id"})
)
public class StudentProgress {

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long id;

	@Min(value=0, message="Mastery cannot be below 0")
	@Max(value=100, message="Mastery cannot be above 100")
	@Column(nullable=false)
	private int masteryPercentage = 0;

	@Column(nullable=false)
	private int completedActivities = 0;

	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="student_id", nullable=false)
	private Student student;

	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="topic_id", nullable=false)
	private Topic topic;

	public StudentProgress() {}

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }

	public int getMasteryPercentage() { return masteryPercentage; }
	public void setMasteryPercentage(int masteryPercentage) { this.masteryPercentage = masteryPercentage; }

	public int getCompletedActivities() { return completedActivities; }
	public void setCompletedActivities(int completedActivities) { this.completedActivities = completedActivities; }

	public Student getStudent() { return student; }
	public void setStudent(Student student) { this.student = student; }

	public Topic getTopic() { return topic; }
	public void setTopic(Topic topic) { this.topic = topic; }
}
