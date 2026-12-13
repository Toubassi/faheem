package com.axsos.faheem.controllers;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.axsos.faheem.services.TeacherService;

@Controller
public class DashboardController {

	private final TeacherService teacherService;

	public DashboardController(TeacherService teacherService) {
		this.teacherService = teacherService;
	}

	@GetMapping("/teacher/dashboard")
	public String teacherDashboard(Principal principal, @RequestParam(defaultValue = "") String search,
			@RequestParam(required = false) Long subjectId, @RequestParam(defaultValue = "true") boolean leastFirst,
			Model model) {
		model.addAllAttributes(teacherService.dashboard(teacherService.current(principal), search, subjectId, leastFirst));
		return "teacherDashboard";
	}
}
