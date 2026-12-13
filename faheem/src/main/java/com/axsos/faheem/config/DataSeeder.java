package com.axsos.faheem.config;

import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.axsos.faheem.models.Student;
import com.axsos.faheem.models.StudentProgress;
import com.axsos.faheem.models.Subject;
import com.axsos.faheem.models.Teacher;
import com.axsos.faheem.repositories.StudentProgressRepository;
import com.axsos.faheem.repositories.StudentRepository;
import com.axsos.faheem.repositories.SubjectRepository;
import com.axsos.faheem.repositories.TeacherRepository;

/*
 * ================================================================
 * TEST DATA ONLY - DELETE THIS FILE BEFORE SUBMITTING
 * ================================================================
 *
 * Puts two teachers, two students, four subjects and a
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
	private final StudentProgressRepository progressRepo;
	private final PasswordEncoder passwordEncoder;

	public DataSeeder(TeacherRepository teacherRepo,
	                  StudentRepository studentRepo,
	                  SubjectRepository subjectRepo,
	                  StudentProgressRepository progressRepo,
	                  PasswordEncoder passwordEncoder) {
		this.teacherRepo = teacherRepo;
		this.studentRepo = studentRepo;
		this.subjectRepo = subjectRepo;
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

		// ---- subjects ----

		Subject maths = saveSubject(teacher, "Mathematics",
			"Numbers, algebra and the shapes behind them.", "📐");

		Subject physics = saveSubject(teacher, "Physics",
			"How things move, push and carry energy.", "🧪");

		Subject english = saveSubject(teacher, "English",
			"Reading closely and writing clearly.", "📚");

		// ---- a second teacher, so the many-to-many is visible ----

		Teacher sara = new Teacher();
		sara.setFirstName("Sara");
		sara.setLastName("Khalil");
		sara.setEmail("sara@faheem.test");
		sara.setPassword(passwordEncoder.encode("password123"));
		teacherRepo.save(sara);

		Subject chemistry = saveSubject(sara, "Chemistry",
			"Atoms, reactions and what holds matter together.", "\u2697\uFE0F");

		// ---- the student, assigned all three subjects ----

		Student student = new Student();
		student.setFirstName("Lina");
		student.setLastName("Odeh");
		student.setUsername("lina");
		student.setPassword(passwordEncoder.encode("password123"));
		student.setTotalXp(240);
		// Student owns the many-to-many, so this is what writes student_teachers
		student.setTeachers(new ArrayList<>(List.of(teacher)));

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

		// ---- progress: one row per subject ----
		saveProgress(student, maths,   62, 34);
		saveProgress(student, physics, 71, 31);
		saveProgress(student, english, 90, 33);

		// ---- a second student, taught by Sara only ----
		// So when Bashar signs in he sees Lina but never Omar.

		Student omar = new Student();
		omar.setFirstName("Omar");
		omar.setLastName("Haddad");
		omar.setUsername("omar");
		omar.setPassword(passwordEncoder.encode("password123"));
		omar.setTotalXp(80);
		omar.setTeachers(new ArrayList<>(List.of(sara)));
		omar.setAssignedSubjects(new ArrayList<>(List.of(chemistry)));
		studentRepo.save(omar);

		saveProgress(omar, chemistry, 55, 8);

		System.out.println("[DataSeeder] test data created.");
		System.out.println("[DataSeeder]   teachers: teacher@faheem.test, sara@faheem.test");
		System.out.println("[DataSeeder]   students: lina, omar");
		System.out.println("[DataSeeder]   password for all of them: password123");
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

	private void saveProgress(Student student, Subject subject, int mastery, int activities) {
		StudentProgress progress = new StudentProgress();
		progress.setStudent(student);
		progress.setSubject(subject);
		progress.setMasteryPercentage(mastery);
		progress.setCompletedActivities(activities);
		progressRepo.save(progress);
	}
}
