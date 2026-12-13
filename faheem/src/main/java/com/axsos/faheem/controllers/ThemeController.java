package com.axsos.faheem.controllers;

import java.security.Principal;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.axsos.faheem.config.StudentPrincipal;
import com.axsos.faheem.config.ThemeAdvice;
import com.axsos.faheem.models.Theme;
import com.axsos.faheem.services.StudentService;
import com.axsos.faheem.services.TeacherService;

/**
 * Saves the sidebar theme preference and reloads the current page.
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
		return "redirect:" + safeBack(back, "/student/", "/student/dashboard");
	}

	@PostMapping("/teacher/theme")
	public String teacherTheme(@RequestParam String theme, @RequestParam(defaultValue = "") String back,
			Principal principal) {
		teacherService.setTheme(teacherService.currentId(principal), theme);
		return "redirect:" + safeBack(back, "/teacher/", "/teacher/dashboard");
	}

	@PostMapping("/admin/theme")
	public String adminTheme(@RequestParam String theme, @RequestParam(defaultValue = "") String back,
			HttpServletRequest request) {
		request.getSession().setAttribute(ThemeAdvice.ADMIN_THEME, Theme.fromId(theme));
		String contextPath = request.getContextPath();
		String path = back.startsWith(contextPath + "/") ? back.substring(contextPath.length()) : "";
		return "redirect:" + safeBack(path, "/admin/", "/admin");
	}

	// Only go back to a page of the same area, never to another site.
	private String safeBack(String back, String area, String fallback) {
		return back.startsWith(area) && !back.contains("//") && !back.contains("\\") ? back : fallback;
	}
}
