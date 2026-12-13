package com.axsos.faheem.controllers;

import java.security.Principal;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.axsos.faheem.config.StudentPrincipal;
import com.axsos.faheem.services.StudentService;
import com.axsos.faheem.services.TeacherService;

/**
 * The dark/light switch in the sidebar, for students and teachers. The
 * choice is saved on the account and the page they were on reloads.
 */
@Controller
public class ThemeController {

	private final StudentService studentService;
	private final TeacherService teacherService;

	public ThemeController(StudentService studentService, TeacherService teacherService) {
		this.studentService = studentService;
		this.teacherService = teacherService;
	}

	@PostMapping("/student/theme")
	public String studentTheme(@RequestParam String theme, @RequestParam(defaultValue = "") String back,
			Authentication authentication) {
		studentService.setTheme(StudentPrincipal.idOf(authentication), theme);
		return "redirect:" + safeBack(back, "/student/");
	}

	@PostMapping("/teacher/theme")
	public String teacherTheme(@RequestParam String theme, @RequestParam(defaultValue = "") String back,
			Principal principal) {
		teacherService.setTheme(teacherService.currentId(principal), theme);
		return "redirect:" + safeBack(back, "/teacher/");
	}

	// Only go back to a page of the same area, never to another site.
	private String safeBack(String back, String area) {
		return back.startsWith(area) && !back.contains("//") && !back.contains("\\") ? back : area + "dashboard";
	}
}
