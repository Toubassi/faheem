package com.axsos.faheem.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.axsos.faheem.models.StudentProgress;

@Repository
public interface StudentProgressRepository extends CrudRepository<StudentProgress, Long> {

	// every progress row for one student, one per subject
	List<StudentProgress> findByStudentId(Long studentId);

	// One student's progress in one subject. Optional because a subject the
	// student never practised has no row (unique on student_id + subject_id).
	Optional<StudentProgress> findByStudentIdAndSubjectId(Long studentId, Long subjectId);
}
