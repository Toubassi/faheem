package com.axsos.faheem.controllers;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.axsos.faheem.services.TeacherService;

@Controller
public class DashboardController {

	private final TeacherService teacherService;

	public DashboardController(TeacherService teacherService) {
		this.teacherService = teacherService;
	}

	@GetMapping("/teacher/dashboard")
	public String teacherDashboard(Principal principal, String search,
			Long subjectId, boolean leastFirst,
			Model model) {
		model.addAllAttributes(teacherService.dashboard(teacherService.current(principal), search, subjectId, leastFirst));
		return "teacherDashboard";
	}

	@PostMapping("/teacher/rewards")
	public String saveReward(@RequestParam String period, @RequestParam String emoji, @RequestParam String name,
			Principal principal, RedirectAttributes redirect) {
		try {
			teacherService.saveReward(teacherService.currentId(principal), period, emoji, name);
			redirect.addFlashAttribute("status", "Reward saved. Your students can see it on their Leaderboards.");
		} catch (IllegalArgumentException problem) {
			redirect.addFlashAttribute("error", problem.getMessage());
		}
		return "redirect:/teacher/dashboard#rewards";
	}

	@PostMapping("/teacher/purchases/{id}/done")
	public String purchaseDone(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
		teacherService.purchaseDone(teacherService.currentId(principal), id);
		redirect.addFlashAttribute("status", "Marked as handed out.");
		return "redirect:/teacher/dashboard#requests";
	}

	@PostMapping("/teacher/reports/{id}/resolve")
	public String reportResolved(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
		teacherService.reportResolved(teacherService.currentId(principal), id);
		redirect.addFlashAttribute("status", "Report marked as checked.");
		return "redirect:/teacher/dashboard#reports";
	}
}
