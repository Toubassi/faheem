package com.axsos.faheem.repositories;

import java.util.Optional;

import org.springframework.data.repository.CrudRepository;

import com.axsos.faheem.models.QuizAttempt;

public interface QuizAttemptRepository extends CrudRepository<QuizAttempt, Long>{

    Optional<QuizAttempt> findByIdAndStudentUsername(Long id, String username);
    
    Optional<QuizAttempt> findBySubmissionTokenAndStudentUsername(String submissionToken, String username);
    
}
