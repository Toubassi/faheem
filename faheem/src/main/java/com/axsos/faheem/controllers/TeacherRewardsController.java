package com.axsos.faheem.controllers;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.axsos.faheem.services.TeacherService;

// The reward for the top student, handing out shop items and checking
// reported questions. All three forms live on the teacher dashboard.
@Controller
public class TeacherRewardsController {

	private final TeacherService teacherService;

	public TeacherRewardsController(TeacherService teacherService) {
		this.teacherService = teacherService;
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
