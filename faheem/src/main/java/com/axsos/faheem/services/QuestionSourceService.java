package com.axsos.faheem.services;

import org.springframework.stereotype.Service;

import com.axsos.faheem.repositories.QuestionSourceRepository;

@Service
public class QuestionSourceService {
	private final QuestionSourceRepository questionSourceRepo;
	
	public QuestionSourceService(QuestionSourceRepository questionSourceRepo) {
		this.questionSourceRepo = questionSourceRepo;
	}
}
