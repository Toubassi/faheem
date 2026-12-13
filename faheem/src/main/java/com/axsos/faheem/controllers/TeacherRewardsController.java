package com.axsos.faheem.controllers;

import java.security.Principal;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.axsos.faheem.models.Teacher;
import com.axsos.faheem.repositories.QuestionReportRepository;
import com.axsos.faheem.repositories.ShopPurchaseRepository;
import com.axsos.faheem.repositories.TeacherRepository;

// The teacher's half of the game: the weekly or monthly reward for the top
// student, handing out shop items, and checking reported questions.
// All three forms live on the teacher dashboard.
@Controller
public class TeacherRewardsController {
	private final TeacherRepository teachers;
	private final ShopPurchaseRepository purchases;
	private final QuestionReportRepository reports;

	public TeacherRewardsController(TeacherRepository teachers, ShopPurchaseRepository purchases,
			QuestionReportRepository reports) {
		this.teachers = teachers;
		this.purchases = purchases;
		this.reports = reports;
	}

	@PostMapping("/teacher/rewards")
	@Transactional
	public String saveReward(@RequestParam String period, @RequestParam String emoji, @RequestParam String name,
			Principal principal, RedirectAttributes redirect) {
		Teacher teacher = teacher(principal);
		String rewardName = name.strip();
		if (rewardName.isEmpty() || rewardName.length() > 60 || emoji.isBlank() || emoji.length() > 16) {
			redirect.addFlashAttribute("rewardError", "Pick an emoji and give the reward a name (up to 60 letters).");
			return "redirect:/teacher/dashboard#rewards";
		}
		teacher.setRewardPeriod("MONTHLY".equals(period) ? "MONTHLY" : "WEEKLY");
		teacher.setRewardEmoji(emoji.strip());
		teacher.setRewardName(rewardName);
		redirect.addFlashAttribute("status", "Reward saved. Your students can see it on their Leaderboards.");
		return "redirect:/teacher/dashboard#rewards";
	}

	@PostMapping("/teacher/purchases/{id}/done")
	@Transactional
	public String purchaseDone(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
		Long teacherId = teacher(principal).getId();
		var purchase = purchases.findOpenForTeacher(teacherId).stream().filter(item -> item.getId().equals(id))
				.findFirst().orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Request not found."));
		purchase.setDone(true);
		purchases.save(purchase);
		redirect.addFlashAttribute("status", "Marked as handed out.");
		return "redirect:/teacher/dashboard#requests";
	}

	@PostMapping("/teacher/reports/{id}/resolve")
	@Transactional
	public String reportResolved(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
		Long teacherId = teacher(principal).getId();
		var report = reports.findOpenForTeacher(teacherId).stream().filter(item -> item.getId().equals(id))
				.findFirst().orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Report not found."));
		report.setResolved(true);
		reports.save(report);
		redirect.addFlashAttribute("status", "Report marked as checked.");
		return "redirect:/teacher/dashboard#reports";
	}

	private Teacher teacher(Principal principal) {
		return teachers.findByEmail(principal.getName())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Teacher account not found."));
	}
}
