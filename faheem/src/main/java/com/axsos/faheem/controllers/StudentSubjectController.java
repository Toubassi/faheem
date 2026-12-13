package com.axsos.faheem.controllers;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.axsos.faheem.config.StudentPrincipal;
import com.axsos.faheem.services.StudentService;

/**
 * The student's side of subjects.
 *
 *   /student/subjects        a card per assigned subject
 *   /student/subjects/{id}   one subject and its mastery
 *
 * StudentService only returns subjects assigned to this student.
 */
@Controller
public class StudentSubjectController {

	private final StudentService studentService;

	public StudentSubjectController(StudentService studentService) {
		this.studentService = studentService;
	}

	@GetMapping("/student/subjects")
	public String subjects(Authentication authentication, Model model) {
		model.addAllAttributes(studentService.subjects(StudentPrincipal.idOf(authentication)));
		return "studentSubjects";
	}

	@GetMapping("/student/subjects/{id}")
	public String subjectDetails(@PathVariable Long id, Authentication authentication, Model model) {
		model.addAllAttributes(studentService.subjectDetails(StudentPrincipal.idOf(authentication), id));
		return "subjectDetails";
	}
}
