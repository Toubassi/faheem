package com.axsos.faheem.services;

import com.axsos.faheem.repositories.StudentRepository;

public class StudentService {
	private final StudentRepository studentRepo;
	
	public StudentService(StudentRepository studentRepo) {
		this.studentRepo = studentRepo;
	}
}
