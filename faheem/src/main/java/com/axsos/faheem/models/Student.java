package com.axsos.faheem.models;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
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

	private LocalDate dailyChallengeDate;
	private Boolean dailyChallengeCorrect;

	@ElementCollection
	@CollectionTable(name = "student_challenge_days", joinColumns = @JoinColumn(name = "student_id"))
	@Column(name = "active_date", nullable = false)
	private Set<LocalDate> challengeDays = new HashSet<>();

	@Column(nullable=false, updatable=false)
	private LocalDateTime createdAt;

	// Gold, like the Ninja Gold assignment: earned from chests and gold packs,
	// spent in the shop. It is never taken away.
	@Column(nullable=false)
	private int gold = 0;

	// Days in a row the student opened Faheem. Missing a calendar day resets it.
	@Column(nullable=false)
	private int loginStreak = 0;
	private LocalDate lastSeenDate;

	// The day the daily quest chest was last opened, so it gives gold once a day.
	private LocalDate chestDate;

	// The AI tutor skin the student is wearing (a ShopItem code), or null for the classic one.
	@Column(length=30)
	private String tutorSkin;

	// Which AI tutor the student chats with (a Tutor code), or null for Kareem.
	private String tutor;

	// XP earned this week and this month, for the teacher's weekly or monthly rewards.
	// Each starts again from 0 when a new week (Monday) or month begins.
	@Column(nullable=false)
	private int weekXp = 0;
	private LocalDate weekStart;
	@Column(nullable=false)
	private int monthXp = 0;
	private LocalDate monthStart;

	/*
	 * The theme this student picked, stored as the enum's id ("forest").
	 *
	 * A plain String, not @Enumerated, so a palette can be renamed or
	 * retired without a database migration - Theme.fromId falls back to
	 * AUTO for anything it does not recognise.
	 */
	@Column(length=20, nullable=false)
	private String theme = "auto";

	/*
	 * The teachers this student learns from.
	 *
	 * Was @ManyToOne (one teacher per student). It is now many-to-many,
	 * so a student can be taught by several teachers and a teacher can
	 * add an existing student to their own class.
	 *
	 * Student is the OWNING side - it carries the @JoinTable - which is
	 * why adding to this list is what actually writes a row. The matching
	 * list on Teacher is marked mappedBy and only reads.
	 */
	@ManyToMany(fetch=FetchType.LAZY)
	@JoinTable(
		name="student_teachers",
		joinColumns=@JoinColumn(name="student_id"),
		inverseJoinColumns=@JoinColumn(name="teacher_id")
	)
	private List<Teacher> teachers = new ArrayList<>();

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

	// A friendly name for the level, shown next to it on the dashboard.
	// Worked out from the level, so it is not stored either.
	@Transient
	public String getLevelTitle() {
		String[] titles = {"Newcomer", "Explorer", "Learner", "Thinker", "Scholar", "Achiever", "Expert"};
		int level = getLevel();
		return level <= titles.length ? titles[level - 1] : "Master";
	}

	// Every XP award goes through here, so the weekly and monthly totals stay in step.
	public void addXp(int xp, LocalDate today) {
		totalXp += xp;
		weekXp = weekXpOn(today) + xp;
		weekStart = today.with(java.time.DayOfWeek.MONDAY);
		monthXp = monthXpOn(today) + xp;
		monthStart = today.withDayOfMonth(1);
	}

	public int weekXpOn(LocalDate today) {
		return today.with(java.time.DayOfWeek.MONDAY).equals(weekStart) ? weekXp : 0;
	}

	public int monthXpOn(LocalDate today) {
		return today.withDayOfMonth(1).equals(monthStart) ? monthXp : 0;
	}

	// Called on each visit: yesterday keeps the streak going, an older day starts it again.
	// Returns true when something changed and needs saving.
	public boolean markSeen(LocalDate today) {
		if (today.equals(lastSeenDate)) return false;
		loginStreak = today.minusDays(1).equals(lastSeenDate) ? loginStreak + 1 : 1;
		lastSeenDate = today;
		return true;
	}

	// The days of the current run of visits, counted back from the last visit.
	public List<LocalDate> visitDays() {
		List<LocalDate> days = new ArrayList<>();
		for (int i = 0; lastSeenDate != null && i < loginStreak; i++) days.add(lastSeenDate.minusDays(i));
		return days;
	}

	public boolean chestOpenedOn(LocalDate today) { return today.equals(chestDate); }

	public void openChest(LocalDate today, int reward) {
		chestDate = today;
		gold += reward;
	}

	public int getGold() { return gold; }
	public void setGold(int gold) { this.gold = gold; }

	public String getTutorSkin() { return tutorSkin; }
	public String getTutor() { return tutor; }
	public void setTutor(String tutor) { this.tutor = tutor; }
	public void setTutorSkin(String tutorSkin) { this.tutorSkin = tutorSkin; }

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

	public Boolean dailyChallengeResult(LocalDate date) {
		return date.equals(dailyChallengeDate) ? dailyChallengeCorrect : null;
	}

	public void recordDailyChallenge(LocalDate date, boolean correct) {
		if (dailyChallengeDate != null) challengeDays.add(dailyChallengeDate);
		challengeDays.add(date);
		dailyChallengeDate = date;
		dailyChallengeCorrect = correct;
	}

	public LocalDateTime getCreatedAt() { return createdAt; }
	public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

	public String getTheme() { return theme; }
	public void setTheme(String theme) { this.theme = theme; }

	public List<Teacher> getTeachers() { return teachers; }
	public void setTeachers(List<Teacher> teachers) { this.teachers = teachers; }

	// convenience: is this teacher one of mine?
	public boolean isTaughtBy(Long teacherId) {
		for (Teacher teacher : teachers) {
			if (teacher.getId().equals(teacherId)) {
				return true;
			}
		}
		return false;
	}

	/*
	 * The schools this student belongs to, A-Z, with no repeats.
	 * Students have no school column: their school is their teachers'
	 * school. A teacher with no school adds nothing; an empty list means
	 * "no school".
	 */
	@Transient
	public List<String> getSchoolNames() {
		java.util.TreeSet<String> names = new java.util.TreeSet<>();
		for (Teacher teacher : teachers) {
			if (teacher.getSchool() != null) names.add(teacher.getSchool().getName());
		}
		return new ArrayList<>(names);
	}

	public List<Subject> getAssignedSubjects() { return assignedSubjects; }
	public void setAssignedSubjects(List<Subject> assignedSubjects) { this.assignedSubjects = assignedSubjects; }

	public List<QuizAttempt> getQuizAttempts() { return quizAttempts; }
	public void setQuizAttempts(List<QuizAttempt> quizAttempts) { this.quizAttempts = quizAttempts; }

	public List<LearningPath> getLearningPaths() { return learningPaths; }
	public void setLearningPaths(List<LearningPath> learningPaths) { this.learningPaths = learningPaths; }

	public List<StudentProgress> getProgressRecords() { return progressRecords; }
	public void setProgressRecords(List<StudentProgress> progressRecords) { this.progressRecords = progressRecords; }
}
