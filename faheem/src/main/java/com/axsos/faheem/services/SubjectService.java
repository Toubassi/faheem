package com.axsos.faheem.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.axsos.faheem.models.Subject;
import com.axsos.faheem.repositories.SubjectRepository;

@Service
public class SubjectService {

	private final SubjectRepository subjectRepo;

	public SubjectService(SubjectRepository subjectRepo) {
		this.subjectRepo = subjectRepo;
	}

	// the subjects one student has been assigned, A-Z
	public List<Subject> findForStudent(Long studentId) {
		return subjectRepo.findByStudentsIdOrderByNameAsc(studentId);
	}

	// the subjects one teacher owns
	public List<Subject> findForTeacher(Long teacherId) {
		return subjectRepo.findByTeacherIdOrderByNameAsc(teacherId);
	}

	// null when the id is not a real subject, so the controller can redirect
	public Subject findById(Long id) {
		return subjectRepo.findById(id).orElse(null);
	}

	/*
	 * Is this subject actually assigned to this student?
	 *
	 * The guard for /student/subjects/{id}. Without it a student could
	 * type another subject's id in the address bar and read a subject
	 * that is not theirs.
	 */
	public boolean isAssignedTo(Long subjectId, Long studentId) {
		for (Subject subject : findForStudent(studentId)) {
			if (subject.getId().equals(subjectId)) {
				return true;
			}
		}
		return false;
	}
}
