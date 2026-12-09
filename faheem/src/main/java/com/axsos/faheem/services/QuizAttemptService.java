package com.axsos.faheem.services;

import org.springframework.stereotype.Service;

import com.axsos.faheem.models.QuizAttempt;
import com.axsos.faheem.repositories.QuizAttemptRepository;

@Service
public class QuizAttemptService {
	private final QuizAttemptRepository quizAttemptRepo;
	
	public QuizAttemptService(QuizAttemptRepository quizAttemptRepository) {
		this.quizAttemptRepo = quizAttemptRepository;
	}
	

    // Find an assessment belonging to a specific student
    public QuizAttempt findStudentAttempt(
            Long id, Long studentId) {

        return quizAttemptRepo
                .findByIdAndStudentId(id, studentId)
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Assessment not found."));
    }

    // Save or update an assessment
    public QuizAttempt saveAttempt(QuizAttempt attempt) {

        return quizAttemptRepo.save(attempt);
    }
}
