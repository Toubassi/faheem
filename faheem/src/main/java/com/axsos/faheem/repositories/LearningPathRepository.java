package com.axsos.faheem.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.repository.CrudRepository;

import com.axsos.faheem.models.LearningPath;

public interface LearningPathRepository extends CrudRepository<LearningPath, Long> {

	// The student's paths of one kind (always LearningPath.SUBJECTS now), oldest first.
	List<LearningPath> findByStudentIdAndAnalysisSourceOrderByCreatedAtAscIdAsc(Long studentId, String analysisSource);

	// The one path a teacher gave a student.
	Optional<LearningPath> findFirstByStudentIdAndTeacherIdAndAnalysisSourceOrderByIdDesc(
			Long studentId, Long teacherId, String analysisSource);

	// Every path a teacher made, for the Learning Paths page.
	List<LearningPath> findByTeacherIdAndAnalysisSourceOrderByCreatedAtDesc(Long teacherId, String analysisSource);

	Optional<LearningPath> findByIdAndTeacherId(Long id, Long teacherId);
}
