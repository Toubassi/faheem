package com.axsos.faheem.services;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.axsos.faheem.forms.StudentEditForm;
import com.axsos.faheem.models.Student;
import com.axsos.faheem.models.Subject;
import com.axsos.faheem.models.Teacher;
import com.axsos.faheem.repositories.StudentRepository;
import com.axsos.faheem.repositories.TeacherRepository;

@Service
public class TeacherStudentService {

	private final StudentRepository students;
	private final TeacherRepository teachers;
	private final PasswordEncoder passwordEncoder;

	public TeacherStudentService(StudentRepository students,
	                             TeacherRepository teachers,
	                             PasswordEncoder passwordEncoder) {
		this.students = students;
		this.teachers = teachers;
		this.passwordEncoder = passwordEncoder;
	}

	@Transactional
	public boolean update(Long id, Long teacherId, StudentEditForm form) {
		Student student = lockStudent(id);
		if (students.existsByUsernameAndIdNot(form.getUsername(), id)) {
			return false;
		}

		Set<Long> selectedIds = new HashSet<>(form.getSubjectIds());

		/*
		 * The subjects on offer are the ACTING teacher's own subjects.
		 *
		 * This used to read student.getTeacher().getSubjects(), which only
		 * worked while a student had exactly one teacher. Now a student can
		 * have several, so "their teacher's subjects" is ambiguous - we ask
		 * for the subjects of whoever is doing the editing.
		 */
		List<Subject> teacherSubjects = teacher(teacherId).getSubjects();
		var selected = teacherSubjects.stream()
				.filter(subject -> selectedIds.contains(subject.getId()))
				.toList();
		if (selected.size() != selectedIds.size()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A selected subject is unavailable.");
		}

		student.setFirstName(form.getFirstName());
		student.setLastName(form.getLastName());
		student.setUsername(form.getUsername());
		if (form.getPassword() != null) {
			student.setPassword(passwordEncoder.encode(form.getPassword()));
		}

		// only touch assignments that belong to this teacher's subjects
		var assignments = student.getAssignedSubjects();
		assignments.removeIf(subject -> subject.getTeacher().getId().equals(teacherId)
				&& !selectedIds.contains(subject.getId()));
		Set<Long> assignedIds = new HashSet<>(assignments.stream().map(Subject::getId).toList());
		selected.stream().filter(subject -> !assignedIds.contains(subject.getId())).forEach(assignments::add);
		return true;
	}

	@Transactional
	public void delete(Long id) {
		students.delete(lockStudent(id));
	}

	/**
	 * Links a student to another teacher.
	 *
	 * Student is the owning side of the many-to-many, so adding to
	 * student.getTeachers() is what writes the student_teachers row.
	 * Adding to teacher.getStudents() would change nothing.
	 */
	@Transactional
	public void addTeacher(Long studentId, Long teacherId) {
		Student student = lockStudent(studentId);
		if (student.isTaughtBy(teacherId)) {
			return;   // already linked, nothing to do
		}
		student.getTeachers().add(teacher(teacherId));
	}

	@Transactional
	public void removeTeacher(Long studentId, Long teacherId) {
		Student student = lockStudent(studentId);
		student.getTeachers().removeIf(teacher -> teacher.getId().equals(teacherId));
	}

	/*
	 * NOTE: this no longer checks who owns the student.
	 *
	 * It used to refuse any student not belonging to the acting teacher.
	 * By design now, any teacher can edit or delete any student account.
	 */
	private Student lockStudent(Long id) {
		return students.findLockedById(id)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND, "Student account not found."));
	}

	private Teacher teacher(Long teacherId) {
		return teachers.findById(teacherId)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND, "Teacher account not found."));
	}
}
