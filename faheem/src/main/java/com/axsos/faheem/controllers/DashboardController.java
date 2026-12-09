package com.axsos.faheem.controllers;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * The teacher dashboard.
 *
 * NOTE: /student/dashboard used to live here too. It now belongs to
 * StudentDashboardController, which loads the student's real figures.
 * Two controllers mapping the same URL makes Spring throw
 * "Ambiguous mapping" and the whole app refuses to start, so there can
 * only ever be one handler per path.
 */
@Controller
public class DashboardController {

	// Principal is whoever is signed in. Spring Security fills it in.
	@GetMapping("/teacher/dashboard")
	public String teacherDashboard(Principal principal, Model model) {
		model.addAttribute("name", principal.getName());
		return "teacherDashboard";
	}
}
