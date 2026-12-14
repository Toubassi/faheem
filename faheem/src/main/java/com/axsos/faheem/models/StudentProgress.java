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
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/*
 * How well one student is doing in one SUBJECT.
 *
 * Topics were removed, so progress is now one row per (student, subject).
 * It lives in a NEW table, subject_progress. The old student_progress table
 * (one row per topic) is left untouched in MySQL: SubjectMigration copies
 * its numbers into this table once (averaged per subject), so no score is
 * lost, and the old table can be dropped by hand after checking.
 */
@Entity
@Table(
	name="subject_progress",
	uniqueConstraints=@UniqueConstraint(columnNames={"student_id","subject_id"})//unique paths for the subjects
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
	@JoinColumn(name="subject_id", nullable=false)
	private Subject subject;

	public StudentProgress() {}

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	public int getMasteryPercentage() { return masteryPercentage; }
	public void setMasteryPercentage(int masteryPercentage) { this.masteryPercentage = masteryPercentage; }
	public int getCompletedActivities() { return completedActivities; }
	public void setCompletedActivities(int completedActivities) { this.completedActivities = completedActivities; }
	public Student getStudent() { return student; }
	public void setStudent(Student student) { this.student = student; }
	public Subject getSubject() { return subject; }
	public void setSubject(Subject subject) { this.subject = subject; }

	// Adds one measured activity (0-100) to the running average.
	public void record(double score) {
		masteryPercentage = (int) Math.round((masteryPercentage * (double) completedActivities + score)
				/ (completedActivities + 1));
		completedActivities++;
	}
}
