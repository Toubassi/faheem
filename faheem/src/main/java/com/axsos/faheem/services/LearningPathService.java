package com.axsos.faheem.services;

import org.springframework.stereotype.Service;

import com.axsos.faheem.repositories.LearningPathRepository;

@Service
public class LearningPathService {
	private final LearningPathRepository learningPathRepo;
	
	public LearningPathService(LearningPathRepository learningPathRepo) {
		this.learningPathRepo = learningPathRepo;
	}
}
