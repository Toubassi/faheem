package com.axsos.faheem.services;

import org.springframework.stereotype.Service;

import com.axsos.faheem.repositories.TeacherRepository;

@Service
public class TeacherService {
	
	private final TeacherRepository teacherRepo;
	
	public TeacherService(TeacherRepository teacherRepo) {
		this.teacherRepo = teacherRepo;
	}
	
}
