package com.axsos.faheem.services;

import org.springframework.stereotype.Service;

import com.axsos.faheem.repositories.DifficultyRepository;

@Service
public class DifficultyService {
	
	private final DifficultyRepository difficultyRepo;
	
	public DifficultyService(DifficultyRepository difficultyRepo) {
		this.difficultyRepo = difficultyRepo;
	}
	
}
