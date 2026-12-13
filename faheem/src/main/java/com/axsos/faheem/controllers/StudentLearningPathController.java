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

import com.axsos.faheem.config.StudentPrincipal;
import com.axsos.faheem.models.LearningPath;
import com.axsos.faheem.models.LearningPathItem;
import com.axsos.faheem.services.LearningPathService;
import com.axsos.faheem.services.StudentRewardsService;
import com.axsos.faheem.services.StudentService;

/**
 * The student's learning paths. A step is finished when the teacher passes
 * an assessment in that subject, so there is no "Mark complete" button.
 */
@Controller
@RequestMapping("/student/learning-path")
public class StudentLearningPathController {

	private final LearningPathService learningPathService;
	private final StudentRewardsService rewardsService;
	private final StudentService studentService;

	public StudentLearningPathController(LearningPathService learningPathService,
			StudentRewardsService rewardsService, StudentService studentService) {
		this.learningPathService = learningPathService;
		this.rewardsService = rewardsService;
		this.studentService = studentService;
	}

	@GetMapping
	public String path(@RequestParam(required = false) Long pathId, Authentication authentication, Model model) {
		Long studentId = StudentPrincipal.idOf(authentication);
		List<LearningPath> paths = learningPathService.pathsOf(studentId);
		LearningPath path = learningPathService.selected(paths, pathId);
		List<LearningPathItem> steps = path == null ? List.of() : path.getItems();
		model.addAttribute("student", studentService.find(studentId));
		model.addAttribute("paths", paths);
		model.addAttribute("path", path);
		model.addAttribute("steps", steps);
		model.addAttribute("completedSteps", path == null ? 0 : path.getCompletedCount());
		model.addAttribute("nextStep", steps.stream().filter(step -> !step.isCompleted()).findFirst().orElse(null));
		model.addAttribute("masteryBySubject", studentService.masteryBySubject(studentId));
		model.addAttribute("pageNames", learningPathService.pageNames(steps.size()));
		model.addAttribute("goldPackStep", StudentRewardsService.GOLD_PACK_STEP);
		model.addAttribute("goldPack", StudentRewardsService.GOLD_PACK);
		return "student-learning-path";
	}

	// Collects the gold pack hidden on the third page of the path.
	@PostMapping("/{pathId}/steps/{itemId}/gold")
	public String claimGold(@PathVariable Long pathId, @PathVariable Long itemId,
			Authentication authentication, RedirectAttributes redirect) {
		if (rewardsService.claimGoldPack(StudentPrincipal.idOf(authentication), pathId, itemId)) {
			redirect.addFlashAttribute("goldPop", StudentRewardsService.GOLD_PACK);
		} else {
			redirect.addFlashAttribute("error", "Finish this page first to open its gold pack.");
		}
		redirect.addAttribute("pathId", pathId);
		return "redirect:/student/learning-path";
	}
}
