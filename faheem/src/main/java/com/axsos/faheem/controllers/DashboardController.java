package com.axsos.faheem.controllers;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

	// Principal is whoever is signed in. Spring Security fills it in.
	@GetMapping("/teacher/dashboard")
	public String teacherDashboard(Principal principal, Model model) {
		model.addAttribute("name", principal.getName());
		return "teacherDashboard";
	}

	@GetMapping("/student/dashboard")
	public String studentDashboard(Principal principal, Model model) {
		model.addAttribute("name", principal.getName());
		return "studentDashboard";
	}
}
