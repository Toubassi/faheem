package com.axsos.faheem.controllers;

import org.springframework.security.core.Authentication;
import com.axsos.faheem.services.StudentPrincipal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.server.ResponseStatusException;

import com.axsos.faheem.dto.TopicPerformance;
import com.axsos.faheem.models.QuizAttempt;
import com.axsos.faheem.models.StudentAnswer;
import com.axsos.faheem.services.AssessmentResultService;
import com.axsos.faheem.services.AiText;

@Controller
public class AssessmentResultController {
	private final AssessmentResultService assessmentResultService;

    public AssessmentResultController(AssessmentResultService assessmentResultService) {
        this.assessmentResultService = assessmentResultService;
    }

    @GetMapping("/student/assessment/{id}/result")
    public String showResult(
            @PathVariable("id") Long id,
            Authentication authentication,
            Model model) {
        QuizAttempt attempt = assessmentResultService.getResult(id, StudentPrincipal.idOf(authentication));

        List<StudentAnswer> answers = assessmentResultService.getAnswers(attempt);

        List<TopicPerformance> performances = assessmentResultService.getTopicPerformance(answers);

        String feedback = attempt.getAiAssessment();

        if (feedback == null || feedback.isBlank()) {

            feedback = assessmentResultService.generateFallbackAssessment(performances);
        }

        model.addAttribute("attempt", attempt);
        model.addAttribute("answers", answers);
        model.addAttribute("performances", performances);
        model.addAttribute("aiAssessment", AiText.readable(feedback));

        return "assessmentResult";
    }
    
    @PostMapping("/student/assessment/{id}/ai")
    @ResponseBody
    public String generateAiAssessment(
            @PathVariable("id") Long id,
            Authentication authentication) {
        QuizAttempt attempt = assessmentResultService.getResult(id, StudentPrincipal.idOf(authentication));

        if (attempt == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Assessment not found");
        }

        List<StudentAnswer> answers =
                assessmentResultService.getAnswers(attempt);

        List<TopicPerformance> performances =
                assessmentResultService.getTopicPerformance(answers);

        return AiText.readable(assessmentResultService.generateAiAssessment(attempt, performances));
    }
}
