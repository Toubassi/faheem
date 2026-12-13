package com.axsos.faheem.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import com.axsos.faheem.models.Theme;
import com.axsos.faheem.repositories.StudentRepository;
import com.axsos.faheem.repositories.TeacherRepository;
import com.axsos.faheem.services.StudentPrincipal;

/**
 * The dark/light switch in the top bar, for students and teachers. It
 * replaced the old Theme page. The choice is saved on the account, so it
 * follows the user to any device, and the page they were on reloads.
 */
@Controller
public class ThemeController {

	private final StudentRepository students;
	private final TeacherRepository teachers;

	public ThemeController(StudentRepository students, TeacherRepository teachers) {
		this.students = students;
		this.teachers = teachers;
	}

	@PostMapping("/student/theme")
	@Transactional
	public String studentTheme(@RequestParam String theme, @RequestParam(defaultValue = "") String back,
			Authentication authentication) {
		students.findById(StudentPrincipal.idOf(authentication))
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student account not found."))
				.setTheme(Theme.fromId(theme).getId());
		return "redirect:" + safeBack(back, "/student/");
	}

	@PostMapping("/teacher/theme")
	@Transactional
	public String teacherTheme(@RequestParam String theme, @RequestParam(defaultValue = "") String back,
			Authentication authentication) {
		teachers.findByEmail(authentication.getName())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Teacher account not found."))
				.setTheme(Theme.fromId(theme).getId());
		return "redirect:" + safeBack(back, "/teacher/");
	}

	// Only go back to a page of the same area, never to another site.
	private String safeBack(String back, String area) {
		return back.startsWith(area) && !back.contains("//") && !back.contains("\\") ? back : area + "dashboard";
	}
}
