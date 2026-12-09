package com.axsos.faheem.repositories;

import java.util.List;

import org.springframework.data.repository.CrudRepository;

import com.axsos.faheem.models.Question;

public interface QuestionRepository extends CrudRepository<Question, Long>{
	 List<Question> findByTopicSubjectIdOrderByIdAsc(
	            Long subjectId);
}
