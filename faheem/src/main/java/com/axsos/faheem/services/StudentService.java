package com.axsos.faheem.services;

import org.springframework.stereotype.Service;

import com.axsos.faheem.models.Student;
import com.axsos.faheem.repositories.StudentRepository;

/*
 * Looks a student up by id. Controllers get the id from
 * StudentPrincipal.idOf(authentication), never from a request parameter,
 * so a student cannot ask for somebody else's record.
 *
 * NOTE: @Service was missing on this class when it was written. Without
 * it Spring never creates the bean and injection fails at startup.
 */
@Service
public class StudentService {

	private final StudentRepository studentRepo;

	public StudentService(StudentRepository studentRepo) {
		this.studentRepo = studentRepo;
	}

	public Student findById(Long id) {
		return studentRepo.findById(id).orElse(null);
	}

}
