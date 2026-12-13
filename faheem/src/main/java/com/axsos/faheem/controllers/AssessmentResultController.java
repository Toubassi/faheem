package com.axsos.faheem.controllers;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.axsos.faheem.config.StudentPrincipal;
import com.axsos.faheem.models.QuizAttempt;
import com.axsos.faheem.services.AssessmentResultService;

@Controller
public class AssessmentResultController {

    private final AssessmentResultService assessmentResultService;

    public AssessmentResultController(AssessmentResultService assessmentResultService) {
        this.assessmentResultService = assessmentResultService;
    }

    @GetMapping("/student/assessment/{id}/result")
    public String showResult(@PathVariable Long id, Authentication authentication, Model model) {
        QuizAttempt attempt = assessmentResultService.getResult(id, StudentPrincipal.idOf(authentication));
        model.addAttribute("attempt", attempt);
        model.addAttribute("answers", assessmentResultService.getAnswers(attempt));
        model.addAttribute("aiAssessment", assessmentResultService.feedback(attempt));
        return "assessmentResult";
    }

    // Called by the result page's script to swap in Gemini's feedback.
    @PostMapping("/student/assessment/{id}/ai")
    @ResponseBody
    public String generateAiAssessment(@PathVariable Long id, Authentication authentication) {
        QuizAttempt attempt = assessmentResultService.getResult(id, StudentPrincipal.idOf(authentication));
        return assessmentResultService.generateAiFeedback(attempt);
    }
}
