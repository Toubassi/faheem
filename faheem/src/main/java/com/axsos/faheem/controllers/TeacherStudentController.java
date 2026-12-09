package com.axsos.faheem.controllers;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.groups.Default;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.axsos.faheem.forms.StudentCreationForm;
import com.axsos.faheem.forms.StudentEditForm;
import com.axsos.faheem.models.Student;
import com.axsos.faheem.models.Subject;
import com.axsos.faheem.models.Teacher;
import com.axsos.faheem.repositories.StudentRepository;
import com.axsos.faheem.repositories.TeacherRepository;
import com.axsos.faheem.services.TeacherStudentService;

@Controller
@RequestMapping("/teacher/students")
public class TeacherStudentController {

	private final StudentRepository studentRepository;
	private final TeacherRepository teacherRepository;
	private final PasswordEncoder passwordEncoder;
	private final TeacherStudentService studentService;

	public TeacherStudentController(StudentRepository studentRepository,
			TeacherRepository teacherRepository, PasswordEncoder passwordEncoder, TeacherStudentService studentService) {
		this.studentRepository = studentRepository;
		this.teacherRepository = teacherRepository;
		this.passwordEncoder = passwordEncoder;
		this.studentService = studentService;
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
	public String createStudent(@Validated({Default.class, StudentCreationForm.OnCreate.class})
			@ModelAttribute("form") StudentCreationForm form,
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

	@GetMapping("/{id}")
	public String details(@PathVariable Long id, Authentication authentication, Model model) {
		Teacher teacher = teacherWithSubjects(authentication);
		Student student = ownedStudent(id, teacher.getId());
		StudentEditForm form = new StudentEditForm();
		form.setFirstName(student.getFirstName());
		form.setLastName(student.getLastName());
		form.setUsername(student.getUsername());
		form.setSubjectIds(student.getAssignedSubjects().stream().map(Subject::getId).toList());
		model.addAttribute("form", form);
		return showDetails(student, teacher, model, List.of());
	}

	@PostMapping("/{id}")
	public String update(@PathVariable Long id, @Valid @ModelAttribute("form") StudentEditForm form,
			BindingResult bindingResult, Authentication authentication, Model model, RedirectAttributes redirect) {
		Teacher teacher = teacherWithSubjects(authentication);
		Student student = ownedStudent(id, teacher.getId());
		List<String> errors = new ArrayList<>();
		bindingResult.getAllErrors().forEach(error -> errors.add(error.getDefaultMessage()));
		if (form.getPassword() != null && (form.getPassword().isBlank()
				|| form.getPassword().getBytes(StandardCharsets.UTF_8).length > 72)) {
			errors.add("Use at least 8 characters and at most 72 UTF-8 bytes for a new password.");
		}
		if (errors.isEmpty()) {
			try {
				if (studentService.update(id, teacher.getId(), form)) {
					redirect.addFlashAttribute("status", "Student account updated.");
					return "redirect:/teacher/students/" + id;
				}
			} catch (DataIntegrityViolationException exception) {
				if (!studentRepository.existsByUsernameAndIdNot(form.getUsername(), id)) {
					throw exception;
				}
			}
			errors.add("That username is already in use.");
		}
		return showDetails(student, teacher, model, errors);
	}

	@GetMapping("/{id}/delete")
	public String confirmDelete(@PathVariable Long id, Authentication authentication, Model model) {
		model.addAttribute("student", ownedStudent(id, currentTeacher(authentication).getId()));
		return "teacher-student-delete";
	}

	@PostMapping("/{id}/delete")
	public String delete(@PathVariable Long id, Authentication authentication, RedirectAttributes redirect) {
		studentService.delete(id, currentTeacher(authentication).getId());
		redirect.addFlashAttribute("status", "Student account deleted.");
		return "redirect:/teacher/students";
	}

	private String showDetails(Student student, Teacher teacher, Model model, List<String> errors) {
		model.addAttribute("student", student);
		model.addAttribute("errors", errors);
		model.addAttribute("availableSubjects", teacher.getSubjects().stream()
				.sorted(Comparator.comparing(Subject::getName, String.CASE_INSENSITIVE_ORDER)).toList());
		return "teacher-student-details";
	}

	private Student ownedStudent(Long id, Long teacherId) {
		return studentRepository.findByIdAndTeacherId(id, teacherId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student account not found."));
	}

	private Teacher teacherWithSubjects(Authentication authentication) {
		return teacherRepository.findWithSubjectsByEmail(authentication.getName())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Teacher account not found."));
	}

	private Teacher currentTeacher(Authentication authentication) {
		return teacherRepository.findByEmail(authentication.getName())
				.orElseThrow(() -> new IllegalStateException("Authenticated teacher account was not found."));
	}
}
