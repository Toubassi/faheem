package com.axsos.faheem.services;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.axsos.faheem.forms.AdminForm;
import com.axsos.faheem.models.Admin;
import com.axsos.faheem.models.QuizAttempt;
import com.axsos.faheem.models.Student;
import com.axsos.faheem.models.Teacher;
import com.axsos.faheem.repositories.AdminRepository;
import com.axsos.faheem.repositories.QuizAttemptRepository;
import com.axsos.faheem.repositories.StudentRepository;
import com.axsos.faheem.repositories.TeacherRepository;

/**
 * The admin Overview, the Admins page, and creating the starting adminRepo.
 */
@Service
public class AdminService {

	private final AdminRepository adminRepo;
	private final TeacherRepository teacherRepo;
	private final StudentRepository studentRepo;
	private final QuizAttemptRepository quizAttemptRepo;
	private final PasswordEncoder passwordEncoder;

	public AdminService(AdminRepository adminRepo, TeacherRepository teacherRepo, StudentRepository studentRepo,
			QuizAttemptRepository quizAttemptRepo, PasswordEncoder passwordEncoder) {
		this.adminRepo = adminRepo;
		this.teacherRepo = teacherRepo;
		this.studentRepo = studentRepo;
		this.quizAttemptRepo = quizAttemptRepo;
		this.passwordEncoder = passwordEncoder;
	}

	/*
	 * Creates the starting admins, all with the same starting password.
	 * Returns lines for the startup log - never the password.
	 *
	 * - password missing or blank: nobody is created
	 * - an admin with that email already exists: left unchanged
	 *   (the stored password is NOT overwritten on every restart)
	 * - a TEACHER already uses that email: skipped, because one email
	 *   cannot be both (the login would not know which one is meant)
	 */
	@Transactional
	public List<String> seedAdmins(List<String> emails, String password) {
		List<String> log = new ArrayList<>();
		if (password == null || password.isBlank()) {
			log.add("FAHEEM_ADMIN_PASSWORD not set, no admins created");
			return log;
		}
		// BCrypt only reads the first 72 bytes, and Spring refuses longer ones
		if (password.length() < 8 || password.getBytes(StandardCharsets.UTF_8).length > 72) {
			log.add("FAHEEM_ADMIN_PASSWORD must be at least 8 characters and at most 72 bytes, no admins created");
			return log;
		}
		for (String email : emails) {
			if (adminRepo.existsByEmail(email)) {
				log.add("admin " + email + " already exists, left unchanged");
			} else if (teacherRepo.existsByEmail(email)) {
				log.add(email + " is a teacher's email, admin NOT created");
			} else {
				Admin admin = new Admin();
				admin.setEmail(email);
				admin.setPassword(passwordEncoder.encode(password));
				adminRepo.save(admin);
				log.add("admin " + email + " created");
			}
		}
		return log;
	}

	// ---- Admins page ----

	public List<Admin> allAdmins() {
		return adminRepo.findAllByOrderByEmailAsc();
	}

	// The checks bean validation cannot do. Empty list = OK.
	public List<String> problemsWith(AdminForm form) {
		List<String> problems = new ArrayList<>();
		if (!Objects.equals(form.getPassword(), form.getConfirmPassword())) {
			problems.add("The passwords do not match.");
		}
		if (form.getPassword() != null && form.getPassword().getBytes(StandardCharsets.UTF_8).length > 72) {
			problems.add("The password must be at most 72 bytes.");
		}
		String email = form.getEmail() == null ? "" : form.getEmail().toLowerCase(Locale.ROOT);
		if (adminRepo.existsByEmail(email)) {
			problems.add("An admin with this email already exists.");
		} else if (teacherRepo.existsByEmail(email)) {
			problems.add("A teacher already uses this email. Use a different email for the admin.");
		}
		return problems;
	}

	// Any signed-in admin can add another one. Call problemsWith first.
	@Transactional
	public Admin createAdmin(AdminForm form) {
		Admin admin = new Admin();
		admin.setEmail(form.getEmail().toLowerCase(Locale.ROOT));
		admin.setPassword(passwordEncoder.encode(form.getPassword()));
		return adminRepo.save(admin);
	}

	// ---- Overview ----

	public long teacherCount() { return teacherRepo.count(); }
	public long studentCount() { return studentRepo.count(); }

	public List<QuizAttempt> recentResults() { return quizAttemptRepo.findTop5ByOrderByCompletedAtDesc(); }
	public List<Student> newestStudents() { return studentRepo.findTop5ByOrderByCreatedAtDesc(); }
	public List<Teacher> newestTeachers() { return teacherRepo.findTop5ByOrderByCreatedAtDesc(); }

	// ---- Students ----

	// every student with their teachers (and the teachers' schools) already loaded, A-Z
	public List<Student> allStudents() {
		return studentRepo.findAllByOrderByFirstNameAscLastNameAsc();
	}

	// every teacher A-Z, for the "teachers" checkboxes on student forms
	public List<Teacher> allTeachers() {
		return teacherRepo.findAllByOrderByFirstNameAscLastNameAsc();
	}
}
