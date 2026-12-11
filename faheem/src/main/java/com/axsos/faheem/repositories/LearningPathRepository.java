package com.axsos.faheem.repositories;

import java.util.Optional;
import java.util.Set;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import com.axsos.faheem.models.LearningPath;

public interface LearningPathRepository extends CrudRepository<LearningPath, Long> {
	@Query("select distinct path.subject.id from LearningPath path where path.student.id = :studentId and path.analysisSource = :source")
	Set<Long> assignedSubjectIds(Long studentId, String source);

	Optional<LearningPath> findFirstByStudentIdAndSubjectIdAndAnalysisSourceOrderByCreatedAtDescIdDesc(
			Long studentId, Long subjectId, String analysisSource);
}
