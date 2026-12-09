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
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

@Entity
@Table(name="students")
public class Student {

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long id;

	@NotBlank(message="First name is required")
	@Size(min=2, max=50, message="First name must be between 2 and 50 characters")
	@Column(nullable=false, length=50)
	private String firstName;

	@NotBlank(message="Last name is required")
	@Size(min=2, max=50, message="Last name must be between 2 and 50 characters")
	@Column(nullable=false, length=50)
	private String lastName;

	// assigned by the teacher - the student logs in with this
	@NotBlank(message="Username is required")
	@Size(min=3, max=50, message="Username must be between 3 and 50 characters")
	@Column(nullable=false, unique=true, length=50)
	private String username;

	// BCrypt hash only
	@NotBlank(message="Password is required")
	@Column(nullable=false, length=100)
	private String password;

	@PositiveOrZero(message="XP cannot be negative")
	@Column(nullable=false)
	private int totalXp = 0;

	@Column(nullable=false, updatable=false)
	private LocalDateTime createdAt;

	// the teacher who created this student
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="teacher_id", nullable=false)
	private Teacher teacher;

	// subjects the teacher assigned to this student
	@ManyToMany(fetch=FetchType.LAZY)
	@JoinTable(
		name="student_subjects",
		joinColumns=@JoinColumn(name="student_id"),
		inverseJoinColumns=@JoinColumn(name="subject_id")
	)
	private List<Subject> assignedSubjects = new ArrayList<>();

	@OneToMany(mappedBy="student", cascade=CascadeType.ALL)
	private List<QuizAttempt> quizAttempts = new ArrayList<>();

	@OneToMany(mappedBy="student", cascade=CascadeType.ALL)
	private List<LearningPath> learningPaths = new ArrayList<>();

	@OneToMany(mappedBy="student", cascade=CascadeType.ALL)
	private List<StudentProgress> progressRecords = new ArrayList<>();

	@OneToMany(mappedBy = "student", cascade = CascadeType.REMOVE)
	private List<TutorTurn> tutorTurns = new ArrayList<>();

	// Practice dates contribute to the streak and are removed with the student.
	@OneToMany(mappedBy = "student", cascade = CascadeType.REMOVE)
	private List<PracticeActivity> practiceActivities = new ArrayList<>();

	public Student() {}

	@PrePersist
	protected void onCreate() {
		this.createdAt = LocalDateTime.now();
	}

	// level is calculated from XP, never stored
	@Transient
	public int getLevel() {
		return (totalXp / 100) + 1;
	}

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }

	public String getFirstName() { return firstName; }
	public void setFirstName(String firstName) { this.firstName = firstName; }

	public String getLastName() { return lastName; }
	public void setLastName(String lastName) { this.lastName = lastName; }

	public String getUsername() { return username; }
	public void setUsername(String username) { this.username = username; }

	public String getPassword() { return password; }
	public void setPassword(String password) { this.password = password; }

	public int getTotalXp() { return totalXp; }
	public void setTotalXp(int totalXp) { this.totalXp = totalXp; }

	public LocalDateTime getCreatedAt() { return createdAt; }
	public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

	public Teacher getTeacher() { return teacher; }
	public void setTeacher(Teacher teacher) { this.teacher = teacher; }

	public List<Subject> getAssignedSubjects() { return assignedSubjects; }
	public void setAssignedSubjects(List<Subject> assignedSubjects) { this.assignedSubjects = assignedSubjects; }

	public List<QuizAttempt> getQuizAttempts() { return quizAttempts; }
	public void setQuizAttempts(List<QuizAttempt> quizAttempts) { this.quizAttempts = quizAttempts; }

	public List<LearningPath> getLearningPaths() { return learningPaths; }
	public void setLearningPaths(List<LearningPath> learningPaths) { this.learningPaths = learningPaths; }

	public List<StudentProgress> getProgressRecords() { return progressRecords; }
	public void setProgressRecords(List<StudentProgress> progressRecords) { this.progressRecords = progressRecords; }
}
