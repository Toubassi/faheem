package com.axsos.faheem.services;

import java.util.HashSet;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.axsos.faheem.forms.StudentEditForm;
import com.axsos.faheem.models.Student;
import com.axsos.faheem.models.Subject;
import com.axsos.faheem.repositories.StudentRepository;

@Service
public class TeacherStudentService {
	private final StudentRepository students;
	private final PasswordEncoder passwordEncoder;

	public TeacherStudentService(StudentRepository students, PasswordEncoder passwordEncoder) {
		this.students = students;
		this.passwordEncoder = passwordEncoder;
	}

	@Transactional
	public boolean update(Long id, Long teacherId, StudentEditForm form) {
		Student student = lockOwnedStudent(id, teacherId);
		if (students.existsByUsernameAndIdNot(form.getUsername(), id)) {
			return false;
		}

		Set<Long> selectedIds = new HashSet<>(form.getSubjectIds());
		var teacherSubjects = student.getTeacher().getSubjects();
		var selected = teacherSubjects.stream().filter(subject -> selectedIds.contains(subject.getId())).toList();
		if (selected.size() != selectedIds.size()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A selected subject is unavailable.");
		}

		student.setFirstName(form.getFirstName());
		student.setLastName(form.getLastName());
		student.setUsername(form.getUsername());
		if (form.getPassword() != null) {
			student.setPassword(passwordEncoder.encode(form.getPassword()));
		}
		var assignments = student.getAssignedSubjects();
		assignments.removeIf(subject -> subject.getTeacher().getId().equals(teacherId)
				&& !selectedIds.contains(subject.getId()));
		Set<Long> assignedIds = new HashSet<>(assignments.stream().map(Subject::getId).toList());
		selected.stream().filter(subject -> !assignedIds.contains(subject.getId())).forEach(assignments::add);
		return true;
	}

	@Transactional
	public void delete(Long id, Long teacherId) {
		students.delete(lockOwnedStudent(id, teacherId));
	}

	private Student lockOwnedStudent(Long id, Long teacherId) {
		return students.findLockedById(id).filter(student -> student.getTeacher().getId().equals(teacherId))
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student account not found."));
	}
}
