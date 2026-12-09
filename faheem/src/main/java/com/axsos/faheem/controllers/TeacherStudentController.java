package com.axsos.faheem.controllers;

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.axsos.faheem.forms.StudentCreationForm;
import com.axsos.faheem.models.Student;
import com.axsos.faheem.models.Teacher;
import com.axsos.faheem.repositories.StudentRepository;
import com.axsos.faheem.repositories.TeacherRepository;

@Controller
@RequestMapping("/teacher/students")
public class TeacherStudentController {

	private final StudentRepository studentRepository;
	private final TeacherRepository teacherRepository;
	private final PasswordEncoder passwordEncoder;

	public TeacherStudentController(StudentRepository studentRepository,
			TeacherRepository teacherRepository, PasswordEncoder passwordEncoder) {
		this.studentRepository = studentRepository;
		this.teacherRepository = teacherRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@GetMapping({"", "/"})
	public String students(Authentication authentication, Model model) {
		Teacher teacher = currentTeacher(authentication);
		model.addAttribute("form", new StudentCreationForm());
		model.addAttribute("students", studentRepository.findByTeacherId(teacher.getId()));
		model.addAttribute("teacherName", teacher.getFirstName());
		return "teacher-students";
	}

	@PostMapping
	public String createStudent(@Valid @ModelAttribute("form") StudentCreationForm form,
			BindingResult bindingResult, Authentication authentication, Model model) {
		List<String> errors = new ArrayList<>();
		if (form.getUsername() != null && studentRepository.existsByUsername(form.getUsername().trim())) {
			errors.add("That username is already in use.");
		}
		bindingResult.getAllErrors().forEach(error -> errors.add(error.getDefaultMessage()));

		if (!errors.isEmpty()) {
			Teacher teacher = currentTeacher(authentication);
			model.addAttribute("errors", errors);
			model.addAttribute("students", studentRepository.findByTeacherId(teacher.getId()));
			model.addAttribute("teacherName", teacher.getFirstName());
			return "teacher-students";
		}

		Student student = new Student();
		student.setFirstName(form.getFirstName().trim());
		student.setLastName(form.getLastName().trim());
		student.setUsername(form.getUsername().trim());
		student.setPassword(passwordEncoder.encode(form.getPassword()));
		student.setTeacher(currentTeacher(authentication));
		studentRepository.save(student);

		return "redirect:/teacher/students?created";
	}

	private Teacher currentTeacher(Authentication authentication) {
		return teacherRepository.findByEmail(authentication.getName())
				.orElseThrow(() -> new IllegalStateException("Authenticated teacher account was not found."));
	}
}
