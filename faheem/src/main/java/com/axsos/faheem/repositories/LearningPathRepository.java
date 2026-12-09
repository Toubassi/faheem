package com.axsos.faheem.repositories;

import java.util.Optional;

import org.springframework.data.repository.CrudRepository;

import com.axsos.faheem.models.LearningPath;

public interface LearningPathRepository extends CrudRepository<LearningPath, Long> {
	Optional<LearningPath> findFirstByStudentIdAndSubjectIdOrderByCreatedAtDescIdDesc(Long studentId, Long subjectId);
public interface LearningPathRepository extends CrudRepository<LearningPath, Long>{

}
