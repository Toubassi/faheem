package com.axsos.faheem.services;

import org.springframework.stereotype.Service;

import com.axsos.faheem.repositories.QuizAttemptRepository;

@Service
public class QuizAttemptService {
	private final QuizAttemptRepository quizAttemptRepo;
	
	public QuizAttemptService(QuizAttemptRepository quizAttemptRepository) {
		this.quizAttemptRepo = quizAttemptRepository;
	}
}
