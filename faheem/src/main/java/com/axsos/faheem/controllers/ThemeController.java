package com.axsos.faheem.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.axsos.faheem.models.Student;
import com.axsos.faheem.models.Teacher;
import com.axsos.faheem.models.Theme;
import com.axsos.faheem.repositories.StudentRepository;
import com.axsos.faheem.repositories.TeacherRepository;
import com.axsos.faheem.services.StudentPrincipal;

/**
 * The theme picker, for students and teachers alike.
 *
 * Both roles get the same three choices and the same page layout; only
 * which row the choice is written to differs. The URLs stay separate
 * because SecurityConfig guards /student/** and /teacher/** with
 * different roles.
 */
@Controller
public class ThemeController {

	private final StudentRepository students;
	private final TeacherRepository teachers;

	public ThemeController(StudentRepository students, TeacherRepository teachers) {
		this.students = students;
		this.teachers = teachers;
	}

	// ---------- student ----------

	@GetMapping("/student/themes")
	public String studentThemes(Authentication authentication, Model model) {
		fill(model, currentStudent(authentication).getTheme(), "/student/themes");
		return "student-themes";
	}

	@PostMapping("/student/themes")
	@Transactional
	public String chooseAsStudent(@RequestParam("theme") String themeId,
	                              Authentication authentication,
	                              RedirectAttributes redirect) {
		Student student = currentStudent(authentication);
		Theme theme = Theme.fromId(themeId);
		student.setTheme(theme.getId());
		redirect.addFlashAttribute("status", theme.getLabel() + " applied.");
		return "redirect:/student/themes";
	}

	// ---------- teacher ----------

	@GetMapping("/teacher/themes")
	public String teacherThemes(Authentication authentication, Model model) {
		fill(model, currentTeacher(authentication).getTheme(), "/teacher/themes");
		return "teacher-themes";
	}

	@PostMapping("/teacher/themes")
	@Transactional
	public String chooseAsTeacher(@RequestParam("theme") String themeId,
	                              Authentication authentication,
	                              RedirectAttributes redirect) {
		Teacher teacher = currentTeacher(authentication);
		Theme theme = Theme.fromId(themeId);
		teacher.setTheme(theme.getId());
		redirect.addFlashAttribute("status", theme.getLabel() + " applied.");
		return "redirect:/teacher/themes";
	}

	// ---------- shared ----------

	/*
	 * themesPath is the form's action. The page is otherwise identical for
	 * both roles, so it is the one thing that has to be told apart.
	 */
	private void fill(Model model, String chosen, String themesPath) {
		model.addAttribute("themes", List.of(Theme.values()));
		model.addAttribute("chosen", chosen);
		model.addAttribute("themesPath", themesPath);
	}

	private Student currentStudent(Authentication authentication) {
		return students.findById(StudentPrincipal.idOf(authentication))
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND, "Student account not found."));
	}

	private Teacher currentTeacher(Authentication authentication) {
		return teachers.findByEmail(authentication.getName())
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND, "Teacher account not found."));
	}
}
