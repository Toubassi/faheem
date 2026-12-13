package com.axsos.faheem.services;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.axsos.faheem.forms.StudentCreationForm;
import com.axsos.faheem.forms.StudentEditForm;
import com.axsos.faheem.models.Student;
import com.axsos.faheem.models.Teacher;
import com.axsos.faheem.repositories.QuestionReportRepository;
import com.axsos.faheem.repositories.ShopPurchaseRepository;
import com.axsos.faheem.repositories.StudentRepository;
import com.axsos.faheem.repositories.TeacherRepository;

/**
 * Admin: create, edit and delete any student, and choose their teacherRepo.
 *
 * A student's school is not stored: it comes from their teacherRepo. So
 * "moving a student to another school" means giving them a teacher of
 * that school.
 */
@Service
public class AdminStudentService {

	private final StudentRepository studentRepo;
	private final TeacherRepository teacherRepo;
	private final ShopPurchaseRepository shopPurchaseRepo;
	private final QuestionReportRepository questionReportRepo;
	private final PasswordEncoder passwordEncoder;

	public AdminStudentService(StudentRepository studentRepo, TeacherRepository teacherRepo,
			ShopPurchaseRepository shopPurchaseRepo, QuestionReportRepository questionReportRepo, PasswordEncoder passwordEncoder) {
		this.studentRepo = studentRepo;
		this.teacherRepo = teacherRepo;
		this.shopPurchaseRepo = shopPurchaseRepo;
		this.questionReportRepo = questionReportRepo;
		this.passwordEncoder = passwordEncoder;
	}

	public Student find(Long id) {
		return studentRepo.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student account not found."));
	}

	// The checks bean validation cannot do. Empty list = OK. id is null for a new student.
	public List<String> problemsWith(StudentCreationForm form, Long id) {
		List<String> problems = new ArrayList<>();
		String username = form.getUsername();
		if (username != null && (id == null ? studentRepo.existsByUsername(username)
				: studentRepo.existsByUsernameAndIdNot(username, id))) {
			problems.add("That username is already in use.");
		}
		if (form.getPassword() != null && form.getPassword().getBytes(StandardCharsets.UTF_8).length > 72) {
			problems.add("The password must be at most 72 bytes.");
		}
		return problems;
	}

	@Transactional
	public Student create(StudentCreationForm form, List<Long> teacherIds) {
		Student student = new Student();
		student.setFirstName(form.getFirstName());
		student.setLastName(form.getLastName());
		student.setUsername(form.getUsername());
		student.setPassword(passwordEncoder.encode(form.getPassword()));
		// Student owns the student_teachers table, so this list is what gets saved
		student.setTeachers(chosenTeachers(teacherIds));
		return studentRepo.save(student);
	}

	// name, username, and the password only when a new one was typed
	@Transactional
	public void update(Long id, StudentEditForm form) {
		Student student = locked(id);
		student.setFirstName(form.getFirstName());
		student.setLastName(form.getLastName());
		student.setUsername(form.getUsername());
		if (form.getPassword() != null) {
			student.setPassword(passwordEncoder.encode(form.getPassword()));
		}
	}

	/*
	 * Sets exactly which teachers this student has. One form covers
	 * assign (tick a teacher), unassign (untick) and move (untick one,
	 * tick another). An empty list leaves the student with no teacher.
	 *
	 * Subjects a teacher assigned stay assigned, the same as when a
	 * teacher removes a student from their own list.
	 */
	@Transactional
	public void setTeachers(Long id, List<Long> teacherIds) {
		Student student = locked(id);
		student.getTeachers().clear();
		student.getTeachers().addAll(chosenTeachers(teacherIds));
	}

	/*
	 * Deletes the student and everything that is only theirs. Quiz
	 * attempts, learning paths, progress, tutor chats and practice days go
	 * with them through the cascades on Student; shop purchases and
	 * question reports have no cascade, so they are removed here first.
	 */
	@Transactional
	public void delete(Long id) {
		Student student = locked(id);
		shopPurchaseRepo.deleteAll(shopPurchaseRepo.findByStudentId(id));
		questionReportRepo.deleteAll(questionReportRepo.findByStudentId(id));
		studentRepo.delete(student);
	}

	private List<Teacher> chosenTeachers(List<Long> teacherIds) {
		List<Teacher> chosen = new ArrayList<>();
		Set<Long> seen = new HashSet<>();
		if (teacherIds == null) return chosen;
		for (Long teacherId : teacherIds) {
			if (teacherId == null || !seen.add(teacherId)) continue;
			chosen.add(teacherRepo.findById(teacherId)
					.orElseThrow(() -> new IllegalArgumentException("A chosen teacher no longer exists.")));
		}
		return chosen;
	}

	private Student locked(Long id) {
		return studentRepo.findLockedById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student account not found."));
	}
}
