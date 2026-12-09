package com.axsos.faheem.services;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.axsos.faheem.models.Teacher;
import com.axsos.faheem.repositories.TeacherRepository;

/**
 * Minimal so the register page works end to end.
 * This file belongs to whoever owns the service layer - extend it there.
 */
@Service
public class TeacherService {

	private final TeacherRepository teacherRepository;
	private final PasswordEncoder passwordEncoder;

	public TeacherService(TeacherRepository teacherRepository, PasswordEncoder passwordEncoder) {
		this.teacherRepository = teacherRepository;
		this.passwordEncoder = passwordEncoder;
	}

	public boolean emailExists(String email) {
		return teacherRepository.existsByEmail(email);
	}

	public Teacher register(Teacher teacher) {
		// the raw password never reaches the database
		teacher.setPassword(passwordEncoder.encode(teacher.getPassword()));
		return teacherRepository.save(teacher);
	}
}
