package com.axsos.faheem.controllers;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.axsos.faheem.models.LearningPathItem;
import com.axsos.faheem.models.StudentProgress;
import com.axsos.faheem.repositories.StudentProgressRepository;
import com.axsos.faheem.services.LearningPathService;
import com.axsos.faheem.services.StudentLearningPathService;
import com.axsos.faheem.services.StudentPrincipal;
import com.axsos.faheem.services.StudentRewardsService;

@Controller
@RequestMapping("/student/learning-path")
public class StudentLearningPathController {
	private static final String[] ORDINALS = {"First", "Second", "Third", "Fourth", "Fifth",
			"Sixth", "Seventh", "Eighth", "Ninth", "Tenth"};
	private final StudentLearningPathService learningPaths;
	private final StudentProgressRepository progress;
	private final StudentRewardsService rewards;

	public StudentLearningPathController(StudentLearningPathService learningPaths,
			StudentProgressRepository progress, StudentRewardsService rewards) {
		this.learningPaths = learningPaths;
		this.progress = progress;
		this.rewards = rewards;
	}

	@GetMapping
	public String path(@RequestParam(required = false) Long subjectId, Authentication authentication, Model model) {
		var overview = learningPaths.overview(StudentPrincipal.idOf(authentication), subjectId);
		List<LearningPathItem> steps = overview.path() == null ? List.of() : overview.path().getItems();
		model.addAttribute("firstName", overview.student().getFirstName());
		model.addAttribute("totalXp", overview.student().getTotalXp());
		model.addAttribute("level", overview.student().getLevel());
		model.addAttribute("subjects", overview.subjects());
		model.addAttribute("selectedSubject", overview.subject());
		model.addAttribute("path", overview.path());
		model.addAttribute("steps", steps);
		model.addAttribute("completedSteps", steps.stream().filter(LearningPathItem::isCompleted).count());
		model.addAttribute("nextStep", steps.stream().filter(step -> !step.isCompleted()).findFirst().orElse(null));
		// How much of each topic's practice set is answered: one set is
		// LearningPathService.PRACTICE_LIMIT questions.
		Map<Long, Integer> percentDone = new HashMap<>();
		for (StudentProgress record : progress.findByStudentId(overview.student().getId())) {
			percentDone.put(record.getTopic().getId(),
					Math.min(100, record.getCompletedActivities() * 100 / LearningPathService.PRACTICE_LIMIT));
		}
		model.addAttribute("percentDone", percentDone);
		// "First page", "Second page"... then "Page 11" after the tenth.
		List<String> pageNames = new java.util.ArrayList<>();
		for (int i = 0; i < steps.size(); i++) pageNames.add(i < ORDINALS.length ? ORDINALS[i] + " page" : "Page " + (i + 1));
		model.addAttribute("pageNames", pageNames);
		model.addAttribute("goldPackStep", StudentRewardsService.GOLD_PACK_STEP);
		model.addAttribute("goldPack", StudentRewardsService.GOLD_PACK);
		return "student-learning-path";
	}

	@PostMapping("/{subjectId}/steps/{itemId}")
	public String complete(@PathVariable Long subjectId, @PathVariable Long itemId, @RequestParam boolean completed,
			Authentication authentication, RedirectAttributes redirect) {
		learningPaths.setCompleted(StudentPrincipal.idOf(authentication), subjectId, itemId, completed);
		// Complete: only the short "Page complete!" pop that fades away (no
		// second green message). Not done: a plain message, as before.
		if (completed) redirect.addFlashAttribute("stepCompleted", true);
		else redirect.addFlashAttribute("status", "Step marked incomplete.");
		return backToPath(subjectId, redirect);
	}

	// Collects the gold pack hidden on the third page of the path.
	@PostMapping("/{subjectId}/steps/{itemId}/gold")
	public String claimGold(@PathVariable Long subjectId, @PathVariable Long itemId,
			Authentication authentication, RedirectAttributes redirect) {
		boolean claimed = rewards.claimGoldPack(StudentPrincipal.idOf(authentication), subjectId, itemId);
		redirect.addFlashAttribute("status", claimed
				? "You found a pack of " + StudentRewardsService.GOLD_PACK + " gold!"
				: "Finish this page first to open its gold pack.");
		if (claimed) redirect.addFlashAttribute("goldPop", StudentRewardsService.GOLD_PACK);
		return backToPath(subjectId, redirect);
	}

	private String backToPath(Long subjectId, RedirectAttributes redirect) {
		redirect.addAttribute("subjectId", subjectId);
		return "redirect:/student/learning-path";
	}
}
