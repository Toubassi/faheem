package com.axsos.faheem.config;

import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.axsos.faheem.models.Difficulty;
import com.axsos.faheem.models.Student;
import com.axsos.faheem.models.StudentProgress;
import com.axsos.faheem.models.Subject;
import com.axsos.faheem.models.Teacher;
import com.axsos.faheem.models.Topic;
import com.axsos.faheem.repositories.StudentProgressRepository;
import com.axsos.faheem.repositories.StudentRepository;
import com.axsos.faheem.repositories.SubjectRepository;
import com.axsos.faheem.repositories.TeacherRepository;
import com.axsos.faheem.repositories.TopicRepository;

/*
 * ================================================================
 * TEST DATA ONLY - DELETE THIS FILE BEFORE SUBMITTING
 * ================================================================
 *
 * Puts one teacher, one student, three subjects, their topics and a
 * set of progress rows into the database so the subject pages have
 * something real to show.
 *
 * Log in with:
 *     teacher   teacher@faheem.test / password123
 *     student   lina                / password123
 *
 * OUTSIDE THE BOOTCAMP BASICS - two things:
 *
 * CommandLineRunner
 *   An interface with one method, run(). Spring Boot calls it once,
 *   automatically, right after the app finishes starting. That is all
 *   it is - a "do this on startup" hook.
 *
 * The existsByEmail check at the top
 *   Makes this safe to run again. Without it you would get a second
 *   copy of everything every time you restart, and the unique
 *   constraints on email / username / subject name would throw.
 */
@Component
public class DataSeeder implements CommandLineRunner {

	private final TeacherRepository teacherRepo;
	private final StudentRepository studentRepo;
	private final SubjectRepository subjectRepo;
	private final TopicRepository topicRepo;
	private final StudentProgressRepository progressRepo;
	private final PasswordEncoder passwordEncoder;

	public DataSeeder(TeacherRepository teacherRepo,
	                  StudentRepository studentRepo,
	                  SubjectRepository subjectRepo,
	                  TopicRepository topicRepo,
	                  StudentProgressRepository progressRepo,
	                  PasswordEncoder passwordEncoder) {
		this.teacherRepo = teacherRepo;
		this.studentRepo = studentRepo;
		this.subjectRepo = subjectRepo;
		this.topicRepo = topicRepo;
		this.progressRepo = progressRepo;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	public void run(String... args) {

		// already seeded - do nothing
		if (teacherRepo.existsByEmail("teacher@faheem.test")) {
			System.out.println("[DataSeeder] test data already present, skipping");
			return;
		}

		Teacher teacher = new Teacher();
		teacher.setFirstName("Bashar");
		teacher.setLastName("Nowar");
		teacher.setEmail("teacher@faheem.test");
		teacher.setPassword(passwordEncoder.encode("password123"));
		teacherRepo.save(teacher);

		// ---- subjects, each with its topics ----

		Subject maths = saveSubject(teacher, "Mathematics",
			"Numbers, algebra and the shapes behind them.", "📐");
		Topic fractions  = saveTopic(maths, "Fractions",     "Parts of a whole, and how to compare them.",  Difficulty.BEGINNER);
		Topic decimals   = saveTopic(maths, "Decimals",      "Place value and rounding.",                   Difficulty.BEGINNER);
		Topic equations  = saveTopic(maths, "Equations",     "Finding the unknown, one step at a time.",    Difficulty.INTERMEDIATE);
		saveTopic(maths, "Word problems", "Turning a sentence into a calculation.", Difficulty.ADVANCED);
		Topic geometry   = saveTopic(maths, "Geometry basics", "Angles, triangles and area.",               Difficulty.INTERMEDIATE);
		Topic ratios     = saveTopic(maths, "Ratios",        "Comparing quantities and scaling them.",      Difficulty.INTERMEDIATE);

		Subject physics = saveSubject(teacher, "Physics",
			"How things move, push and carry energy.", "🧪");
		Topic forces = saveTopic(physics, "Forces", "Push, pull and what balances out.",      Difficulty.BEGINNER);
		Topic motion = saveTopic(physics, "Motion", "Speed, distance and time together.",     Difficulty.BEGINNER);
		Topic energy = saveTopic(physics, "Energy", "Where it comes from and where it goes.", Difficulty.INTERMEDIATE);
		Topic waves  = saveTopic(physics, "Waves",  "Sound, light and what they share.",      Difficulty.ADVANCED);

		Subject english = saveSubject(teacher, "English",
			"Reading closely and writing clearly.", "📚");
		Topic grammar = saveTopic(english, "Grammar", "Sentence structure and punctuation.", Difficulty.BEGINNER);
		Topic reading = saveTopic(english, "Reading", "Finding the point of a passage.",     Difficulty.INTERMEDIATE);
		Topic writing = saveTopic(english, "Writing", "Building a paragraph that holds up.", Difficulty.ADVANCED);

		// ---- the student, assigned all three subjects ----

		Student student = new Student();
		student.setFirstName("Lina");
		student.setLastName("Odeh");
		student.setUsername("lina");
		student.setPassword(passwordEncoder.encode("password123"));
		student.setTotalXp(240);
		student.setTeacher(teacher);

		/*
		 * Student is the owning side of the many-to-many (it carries the
		 * @JoinTable), so setting the list here and saving the student is
		 * what writes the student_subjects rows.
		 */
		List<Subject> assigned = new ArrayList<>();
		assigned.add(maths);
		assigned.add(physics);
		assigned.add(english);
		student.setAssignedSubjects(assigned);
		studentRepo.save(student);

		// ---- progress: one row per topic they have attempted ----
		// Mathematics averages ~52% with two weak topics
		saveProgress(student, fractions, 90, 12);
		saveProgress(student, decimals,  72,  8);
		saveProgress(student, equations, 30,  3);
		saveProgress(student, geometry,  65,  6);
		saveProgress(student, ratios,    58,  5);
		// "Word problems" gets no row on purpose: never attempted, so the
		// page shows it at 0% and counts it as weak.

		// Physics averages ~71% with one weak topic
		saveProgress(student, forces, 82, 9);
		saveProgress(student, motion, 88, 11);
		saveProgress(student, energy, 76, 7);
		saveProgress(student, waves,  40, 4);

		// English fully mastered
		saveProgress(student, grammar, 95, 14);
		saveProgress(student, reading, 90, 10);
		saveProgress(student, writing, 85, 9);

		System.out.println("[DataSeeder] test data created: teacher@faheem.test / lina, password123");
	}

	// ---- small helpers, so run() stays readable ----

	private Subject saveSubject(Teacher teacher, String name, String description, String icon) {
		Subject subject = new Subject();
		subject.setName(name);
		subject.setDescription(description);
		subject.setIcon(icon);
		subject.setTeacher(teacher);
		return subjectRepo.save(subject);
	}

	private Topic saveTopic(Subject subject, String name, String description, Difficulty difficulty) {
		Topic topic = new Topic();
		topic.setName(name);
		topic.setDescription(description);
		topic.setDifficulty(difficulty);
		topic.setSubject(subject);
		return topicRepo.save(topic);
	}

	private void saveProgress(Student student, Topic topic, int mastery, int activities) {
		StudentProgress progress = new StudentProgress();
		progress.setStudent(student);
		progress.setTopic(topic);
		progress.setMasteryPercentage(mastery);
		progress.setCompletedActivities(activities);
		progressRepo.save(progress);
	}
}
