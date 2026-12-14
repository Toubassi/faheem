package com.axsos.faheem.controllers;

import jakarta.servlet.http.HttpSession;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.axsos.faheem.config.StudentPrincipal;
import com.axsos.faheem.services.DailyChallengeService;
import com.axsos.faheem.services.StudentRewardsService;
import com.axsos.faheem.services.StudentService;

@Controller
public class StudentDashboardController {

	private final StudentService studentService;
	private final DailyChallengeService dailyChallengeService;
	private final StudentRewardsService rewardsService;

	public StudentDashboardController(StudentService studentService, DailyChallengeService dailyChallengeService,
			StudentRewardsService rewardsService) {
		this.studentService = studentService;
		this.dailyChallengeService = dailyChallengeService;
		this.rewardsService = rewardsService;
	}

	@GetMapping("/student/dashboard")
	public String dashboard(Authentication authentication, HttpSession session, Model model) {
		// The Level / XP card shows once per sign-in; signing out ends the session.
		boolean showLevelCard = session.getAttribute("levelCardShown") == null;
		session.setAttribute("levelCardShown", true);
		model.addAllAttributes(studentService.dashboard(StudentPrincipal.idOf(authentication), showLevelCard));
		return "student-dashboard";
	}

	// @ResponseBody returns JSON for the challenge card's script.
	@GetMapping("/student/dashboard/daily-challenge")
	@ResponseBody
	public DailyChallengeService.Challenge dailyChallenge(Authentication authentication) {
		return dailyChallengeService.today(StudentPrincipal.idOf(authentication));
	}

	@PostMapping("/student/dashboard/daily-challenge")
	@ResponseBody
	public DailyChallengeService.Challenge answerDailyChallenge(Authentication authentication,
			@RequestParam String date, @RequestParam int choice) {
		return dailyChallengeService.answer(StudentPrincipal.idOf(authentication), date, choice);
	}

	// Opens today's quest chest for gold, once every quest is done.
	@PostMapping("/student/dashboard/chest")
	public String openChest(Authentication authentication, RedirectAttributes redirect) {
		if (rewardsService.openChest(StudentPrincipal.idOf(authentication))) {
			redirect.addFlashAttribute("goldPop", StudentRewardsService.CHEST_GOLD);
		} else {
			redirect.addFlashAttribute("error", "Finish all of today's quests to open the chest.");
		}
		return "redirect:/student/dashboard#quests"; //using # because its i=on the dashboard not a whole page
	}

	@GetMapping("/student/leaderboards")
	public String leaderboards(Authentication authentication, Model model) {
		model.addAllAttributes(studentService.leaderboards(StudentPrincipal.idOf(authentication)));
		return "student-leaderboards";
	}

	// Old bookmarks of My Progress land on Leaderboards.
	@GetMapping("/student/progress")
	public String progress() {
		return "redirect:/student/leaderboards";
	}
}
