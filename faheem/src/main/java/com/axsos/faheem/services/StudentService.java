package com.axsos.faheem.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.axsos.faheem.models.Student;
import com.axsos.faheem.repositories.StudentRepository;

/*
 * NOTE: @Service was missing on this class. Without it Spring never
 * creates the bean, so nothing can inject StudentService and the app
 * fails the moment a controller asks for it.
 */
@Service
public class StudentService {

	private final StudentRepository studentRepo;

	public StudentService(StudentRepository studentRepo) {
		this.studentRepo = studentRepo;
	}
	
	public Student saveStudent(Student student) {
	    return studentRepo.save(student);
	}

	/*
	 * The signed-in student.
	 *
	 * Spring Security gives a controller the username through
	 * Principal.getName(), and this turns it back into our Student.
	 * Returns null if there is no such student, so the controller can
	 * send them back to the login page.
	 */
	public Student findByUsername(String username) {
		return studentRepo.findByUsername(username).orElse(null);
	}

	public Student findById(Long id) {
		return studentRepo.findById(id).orElse(null);
	}

	// every student this teacher teaches
	public List<Student> findByTeacher(Long teacherId) {
		return studentRepo.findByTeachersIdOrderByFirstNameAsc(teacherId);
	}
}
