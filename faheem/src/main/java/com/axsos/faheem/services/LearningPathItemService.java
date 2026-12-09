package com.axsos.faheem.services;

import org.springframework.stereotype.Service;

import com.axsos.faheem.repositories.LearningPathItemRepository;

@Service
public class LearningPathItemService {
	private final LearningPathItemRepository learningPathItemRepo;
	
	public LearningPathItemService(LearningPathItemRepository learningPathItemRepo) {
		this.learningPathItemRepo = learningPathItemRepo;
	}
}
