package com.axsos.faheem.services;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.axsos.faheem.forms.TeacherRegistrationForm;
import com.axsos.faheem.models.Question;
import com.axsos.faheem.models.School;
import com.axsos.faheem.models.Student;
import com.axsos.faheem.models.Teacher;
import com.axsos.faheem.repositories.AdminRepository;
import com.axsos.faheem.repositories.QuestionRepository;
import com.axsos.faheem.repositories.SchoolRepository;
import com.axsos.faheem.repositories.StudentRepository;
import com.axsos.faheem.repositories.SubjectRepository;
import com.axsos.faheem.repositories.TeacherRepository;
import com.axsos.faheem.repositories.TeacherRepository.AdminTeacherRow;

/**
 * Admin: list, add, disable and delete teacher accounts.
 *
 * Teachers can no longer register themselves (/register is closed), so
 * this is now the only way a teacher account is made.
 */
@Service
public class AdminTeacherService {

	private final TeacherRepository teachers;
	private final StudentRepository students;
	private final SubjectRepository subjects;
	private final QuestionRepository questions;
	private final SchoolRepository schools;
	private final AdminRepository admins;
	private final PasswordEncoder passwordEncoder;

	public AdminTeacherService(TeacherRepository teachers, StudentRepository students, SubjectRepository subjects,
			QuestionRepository questions, SchoolRepository schools, AdminRepository admins,
			PasswordEncoder passwordEncoder) {
		this.teachers = teachers;
		this.students = students;
		this.subjects = subjects;
		this.questions = questions;
		this.schools = schools;
		this.admins = admins;
		this.passwordEncoder = passwordEncoder;
	}

	public List<AdminTeacherRow> allTeachers() {
		return teachers.findAdminRows();
	}

	public Teacher find(Long id) {
		return teachers.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Teacher account not found."));
	}

	public long subjectCount(Long teacherId) {
		return subjects.countByTeacherId(teacherId);
	}

	// The checks the bean validation on the form cannot do. Empty list = OK.
	public List<String> problemsWith(TeacherRegistrationForm form) {
		List<String> problems = new ArrayList<>();
		if (!Objects.equals(form.getPassword(), form.getConfirmPassword())) {
			problems.add("The passwords do not match.");
		}
		if (form.getPassword() != null && form.getPassword().getBytes(StandardCharsets.UTF_8).length > 72) {
			problems.add("The password must be at most 72 bytes.");
		}
		String email = form.getEmail() == null ? "" : form.getEmail().trim().toLowerCase(Locale.ROOT);
		if (teachers.existsByEmail(email)) {
			problems.add("An account already exists for this email.");
		} else if (admins.existsByEmail(email)) {
			// one email cannot be both: the login would not know which account is meant
			problems.add("An admin already uses this email.");
		}
		return problems;
	}

	// Same steps the old /register used, plus an optional school (null = none). Call problemsWith first.
	@Transactional
	public Teacher create(TeacherRegistrationForm form, Long schoolId) {
		Teacher teacher = new Teacher();
		teacher.setSchool(school(schoolId));
		teacher.setFirstName(form.getFirstName().trim());
		teacher.setLastName(form.getLastName().trim());
		teacher.setEmail(form.getEmail().trim().toLowerCase(Locale.ROOT));
		teacher.setPassword(passwordEncoder.encode(form.getPassword()));
		return teachers.save(teacher);
	}

	/*
	 * Puts a teacher in a school, moves them to another one, or (schoolId
	 * null) takes them out of any school. Their students follow them
	 * automatically, because a student's school comes from their teachers.
	 */
	@Transactional
	public void setSchool(Long teacherId, Long schoolId) {
		Teacher teacher = teachers.findLockedById(teacherId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Teacher account not found."));
		teacher.setSchool(school(schoolId));
	}

	// Unassigns only if the teacher really is in this school (a stale page cannot move someone else).
	@Transactional
	public void removeFromSchool(Long teacherId, Long schoolId) {
		Teacher teacher = teachers.findLockedById(teacherId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Teacher account not found."));
		if (teacher.getSchool() == null || !teacher.getSchool().getId().equals(schoolId)) {
			throw new IllegalArgumentException("That teacher is not in this school.");
		}
		teacher.setSchool(null);
	}

	public List<School> schoolChoices() {
		return schools.findAllByOrderByNameAsc();
	}

	private School school(Long schoolId) {
		if (schoolId == null) return null;
		return schools.findById(schoolId)
				.orElseThrow(() -> new IllegalArgumentException("That school no longer exists."));
	}

	// Disabled teachers cannot sign in (see FaheemUserDetailsService). Nothing else changes.
	@Transactional
	public void setDisabled(Long id, boolean disabled) {
		Teacher teacher = teachers.findLockedById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Teacher account not found."));
		teacher.setDisabled(disabled);
	}

	/*
	 * Deletes a teacher account.
	 *
	 * Refused while the teacher still owns subjects: Teacher.subjects has
	 * cascade=ALL, so deleting the teacher would silently delete their
	 * subjects, topics and questions too. The admin moves those subjects
	 * to another teacher first (Subjects page), or disables the teacher.
	 *
	 * Otherwise:
	 * - their students are kept; only the link to this teacher is removed
	 *   (Student owns the student_teachers table, so we edit student.getTeachers())
	 * - questions they wrote are kept, with no author
	 */
	@Transactional
	public void delete(Long id) {
		Teacher teacher = teachers.findLockedById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Teacher account not found."));
		long owned = subjects.countByTeacherId(id);
		if (owned > 0) {
			throw new IllegalArgumentException(teacher.getFirstName() + " still owns " + owned
					+ (owned == 1 ? " subject" : " subjects")
					+ ". Disable the account instead, or the teacher deletes those subjects first.");
		}
		for (Student student : students.findByTeachersIdOrderByFirstNameAsc(id)) {
			student.getTeachers().removeIf(linked -> linked.getId().equals(id));
		}
		for (Question question : questions.findByTeacherId(id)) {
			question.setTeacher(null);
		}
		teachers.delete(teacher);
	}
}
