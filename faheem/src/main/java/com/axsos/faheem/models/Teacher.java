package com.axsos.faheem.models;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import org.hibernate.annotations.ColumnDefault;



@Entity
@Table(name="teachers")
public class Teacher {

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

	// the teacher logs in with this
	@NotBlank(message="Email is required")
	@Email(message="Enter a valid email address")
	@Size(max=120, message="Email must be at most 120 characters")
	@Column(nullable=false, unique=true, length=120)
	private String email;

	// BCrypt hash only
	@NotBlank(message="Password is required")
	@Column(nullable=false, length=100)
	private String password;

	@Column(nullable=false, updatable=false)
	private LocalDateTime createdAt;

	/*
	 * Set by the admin. A disabled teacher cannot sign in, but their
	 * subjects, students and questions stay as they are.
	 *
	 * "disabled" (default false) rather than "enabled" (default true), so
	 * every existing teacher stays active when the column is added.
	 *
	 * OUTSIDE THE BOOTCAMP BASICS: @ColumnDefault (a Hibernate annotation).
	 * It makes Hibernate write "default false" into the ALTER TABLE. Without
	 * it, adding a NOT NULL column to a table that already has rows fails on
	 * strict databases (H2 refused it in testing). MySQL fills old rows with
	 * 0 anyway, but this way it works on every database.
	 */
	@ColumnDefault("false")
	@Column(nullable=false)
	private boolean disabled = false;

	/*
	 * The school this teacher works at, set by the admin. OPTIONAL: null
	 * means "no school" (the column allows NULL), so existing teachers
	 * simply have none after Hibernate adds the column.
	 */
	@ManyToOne(fetch=FetchType.LAZY)
	@JoinColumn(name="school_id")
	private School school;

	/*
	 * The theme this teacher picked, stored as the enum's id ("dark").
	 * Same shape as Student.theme: a plain String, so a theme can be
	 * renamed or retired without a database migration.
	 */
	@Column(length=20, nullable=false)
	private String theme = "auto";

	// The reward the teacher offers the top student on the leaderboard,
	// e.g. "WEEKLY", "🍪", "A cookie". Null until the teacher picks one.
	@Column(length=10)
	private String rewardPeriod;
	@Column(length=16)
	private String rewardEmoji;
	@Column(length=60)
	private String rewardName;

	@OneToMany(mappedBy="teacher", cascade=CascadeType.ALL)
	private List<Subject> subjects = new ArrayList<>();

	@OneToMany(mappedBy="teacher")
	private List<Question> questions = new ArrayList<>();

	/*
	 * The students this teacher teaches. Read-only side of the
	 * many-to-many: Student carries the @JoinTable, so a link is created
	 * by adding to student.getTeachers(), not to this list.
	 *
	 * NOTE: cascade=CascadeType.ALL was removed deliberately. It made
	 * sense when a student had exactly one teacher, but now deleting a
	 * teacher would delete students who still belong to other teachers.
	 */
	@ManyToMany(mappedBy="teachers")
	private List<Student> students = new ArrayList<>();

	public Teacher() {}

	@PrePersist
	protected void onCreate() {
		this.createdAt = LocalDateTime.now();
	}

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }

	public String getFirstName() { return firstName; }
	public void setFirstName(String firstName) { this.firstName = firstName; }

	public String getLastName() { return lastName; }
	public void setLastName(String lastName) { this.lastName = lastName; }

	public String getEmail() { return email; }
	public void setEmail(String email) { this.email = email; }

	public String getPassword() { return password; }
	public void setPassword(String password) { this.password = password; }

	public LocalDateTime getCreatedAt() { return createdAt; }
	public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

	public String getRewardPeriod() { return rewardPeriod; }
	public void setRewardPeriod(String rewardPeriod) { this.rewardPeriod = rewardPeriod; }
	public String getRewardEmoji() { return rewardEmoji; }
	public void setRewardEmoji(String rewardEmoji) { this.rewardEmoji = rewardEmoji; }
	public String getRewardName() { return rewardName; }
	public void setRewardName(String rewardName) { this.rewardName = rewardName; }

	public School getSchool() { return school; }
	public void setSchool(School school) { this.school = school; }

	public boolean isDisabled() { return disabled; }
	public void setDisabled(boolean disabled) { this.disabled = disabled; }

	public String getTheme() { return theme; }
	public void setTheme(String theme) { this.theme = theme; }

	public List<Subject> getSubjects() { return subjects; }
	public void setSubjects(List<Subject> subjects) { this.subjects = subjects; }

	public List<Question> getQuestions() { return questions; }
	public void setQuestions(List<Question> questions) { this.questions = questions; }

	public List<Student> getStudents() { return students; }
	public void setStudents(List<Student> students) { this.students = students; }
}
