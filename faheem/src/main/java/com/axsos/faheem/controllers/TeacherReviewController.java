package com.axsos.faheem.controllers;

import java.security.Principal;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.axsos.faheem.repositories.TeacherRepository;
import com.axsos.faheem.services.AssessmentReviewService;

// The teacher's Passed / Not passed buttons on the dashboard's
// "Assessments to review" panel. The rules live in AssessmentReviewService.
@Controller
public class TeacherReviewController {
	private final TeacherRepository teachers;
	private final AssessmentReviewService reviews;

	public TeacherReviewController(TeacherRepository teachers, AssessmentReviewService reviews) {
		this.teachers = teachers;
		this.reviews = reviews;
	}

	@PostMapping("/teacher/attempts/{id}/review")
	public String review(@PathVariable Long id, @RequestParam boolean passed, Principal principal,
			RedirectAttributes redirect) {
		Long teacherId = teachers.findByEmail(principal.getName())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Teacher account not found."))
				.getId();
		int steps = reviews.review(teacherId, id, passed);
		String message = passed ? "Marked as passed." : "Marked as not passed.";
		if (steps > 0) message += steps == 1 ? " 1 learning path step was completed." : " " + steps + " learning path steps were completed.";
		redirect.addFlashAttribute("status", message);
		return "redirect:/teacher/dashboard#reviews";
	}
}
