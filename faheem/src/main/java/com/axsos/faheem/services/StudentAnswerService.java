package com.axsos.faheem.services;

import org.springframework.stereotype.Service;

import com.axsos.faheem.repositories.StudentAnswerRepository;

@Service
public class StudentAnswerService {
	public final StudentAnswerRepository studentAnswerRepo;
	
	public StudentAnswerService(StudentAnswerRepository studentAnswerRepo) {
		this.studentAnswerRepo = studentAnswerRepo;
	}
}
