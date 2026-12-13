package com.axsos.faheem.controllers;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.axsos.faheem.models.QuizAttempt;
import com.axsos.faheem.services.AssessmentReviewService;
import com.axsos.faheem.services.TeacherService;

/**
 * The teacher checks one try: the answers, the earlier tries of the same
 * assessment, and the Passed / Retake buttons. The rules live in
 * AssessmentReviewService.
 */
@Controller
public class TeacherReviewController {

	private final TeacherService teacherService;
	private final AssessmentReviewService reviewService;

	public TeacherReviewController(TeacherService teacherService, AssessmentReviewService reviewService) {
		this.teacherService = teacherService;
		this.reviewService = reviewService;
	}

	@GetMapping("/teacher/attempts/{id}")
	public String attempt(@PathVariable Long id, Principal principal, Model model) {
		QuizAttempt attempt = reviewService.attemptForTeacher(teacherService.currentId(principal), id);
		model.addAttribute("attempt", attempt);
		model.addAttribute("answers", reviewService.answersOf(attempt));
		model.addAttribute("tries", reviewService.triesOfSameAssessment(attempt));
		return "teacher-attempt";
	}

	@PostMapping("/teacher/attempts/{id}/review")
	public String review(@PathVariable Long id, @RequestParam boolean passed, Principal principal,
			RedirectAttributes redirect) {
		try {
			int steps = reviewService.review(teacherService.currentId(principal), id, passed);
			String message = passed ? "Marked as passed. The XP was added." : "Retake opened: the student can try once more.";
			if (steps > 0) message += steps == 1 ? " 1 learning path step was completed."
					: " " + steps + " learning path steps were completed.";
			redirect.addFlashAttribute("status", message);
		} catch (IllegalStateException alreadyReviewed) {
			redirect.addFlashAttribute("error", alreadyReviewed.getMessage());
		}
		return "redirect:/teacher/attempts/" + id;
	}
}
