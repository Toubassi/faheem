package com.axsos.faheem.repositories;

import java.util.List;

import org.springframework.data.repository.CrudRepository;

import com.axsos.faheem.models.StudentAnswer;

public interface StudentAnswerRepository extends CrudRepository<StudentAnswer, Long>{
	List<StudentAnswer> findByQuizAttemptId(Long attemptId);
}
