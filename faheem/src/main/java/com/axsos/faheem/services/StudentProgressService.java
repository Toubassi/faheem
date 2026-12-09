package com.axsos.faheem.services;

import org.springframework.stereotype.Service;

import com.axsos.faheem.repositories.StudentProgressRepository;

@Service
public class StudentProgressService {
	private final StudentProgressRepository studentProgressRepo;
	
	public StudentProgressService(StudentProgressRepository studentProgressRepository) {
		this.studentProgressRepo = studentProgressRepository;
	}
}
