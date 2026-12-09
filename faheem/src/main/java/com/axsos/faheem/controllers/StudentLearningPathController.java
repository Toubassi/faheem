package com.axsos.faheem.controllers;

import java.util.List;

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
import com.axsos.faheem.services.StudentLearningPathService;
import com.axsos.faheem.services.StudentPrincipal;

@Controller
@RequestMapping("/student/learning-path")
public class StudentLearningPathController {
	private final StudentLearningPathService learningPaths;

	public StudentLearningPathController(StudentLearningPathService learningPaths) {
		this.learningPaths = learningPaths;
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
		model.addAttribute("canCreate", overview.canCreate());
		model.addAttribute("steps", steps);
		model.addAttribute("completedSteps", steps.stream().filter(LearningPathItem::isCompleted).count());
		model.addAttribute("nextStep", steps.stream().filter(step -> !step.isCompleted()).findFirst().orElse(null));
		return "student-learning-path";
	}

	@PostMapping("/{subjectId}")
	public String create(@PathVariable Long subjectId, Authentication authentication, RedirectAttributes redirect) {
		if (learningPaths.create(StudentPrincipal.idOf(authentication), subjectId)) {
			redirect.addFlashAttribute("status", "Your learning path is ready.");
		}
		return backToPath(subjectId, redirect);
	}

	@PostMapping("/{subjectId}/steps/{itemId}")
	public String complete(@PathVariable Long subjectId, @PathVariable Long itemId, @RequestParam boolean completed,
			Authentication authentication, RedirectAttributes redirect) {
		learningPaths.setCompleted(StudentPrincipal.idOf(authentication), subjectId, itemId, completed);
		redirect.addFlashAttribute("status", completed ? "Step marked complete." : "Step marked incomplete.");
		return backToPath(subjectId, redirect);
	}

	private String backToPath(Long subjectId, RedirectAttributes redirect) {
		redirect.addAttribute("subjectId", subjectId);
		return "redirect:/student/learning-path";
	}
}
