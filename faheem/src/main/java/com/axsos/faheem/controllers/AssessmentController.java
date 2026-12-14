package com.axsos.faheem.controllers;

import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.axsos.faheem.config.StudentPrincipal;
import com.axsos.faheem.models.QuizAttempt;
import com.axsos.faheem.services.StudentAssessmentService;

/**
 * The student's assessments: the list by subject, the one-page form and
 * the submit. Scoring and the "one try, then the teacher decides" rule live
 * in StudentAssessmentService.
 */
@Controller
public class AssessmentController {

    private final StudentAssessmentService studentAssessmentService;

    public AssessmentController(StudentAssessmentService studentAssessmentService) {
        this.studentAssessmentService = studentAssessmentService;
    }

    @GetMapping("/student/assessments")
    public String assessments(Authentication authentication, Model model) {
        Long studentId = StudentPrincipal.idOf(authentication);
        model.addAttribute("groups", studentAssessmentService.overview(studentId));
        model.addAttribute("history", studentAssessmentService.history(studentId));
        model.addAttribute("xpPerCorrect", StudentAssessmentService.XP_PER_CORRECT);
        return "student-assessments";
    }

    @GetMapping("/student/assessments/{id}")
    public String take(@PathVariable Long id, Authentication authentication, Model model,
            RedirectAttributes redirect //this is for temporary data to show (the flash attributes)
            ) {
        Long studentId = StudentPrincipal.idOf(authentication);
        if (!studentAssessmentService.canStart(studentId, id)) {
            redirect.addFlashAttribute("error", "You cannot start this assessment again until your teacher asks for a retake.");
            return "redirect:/student/assessments";
        }
        model.addAttribute("assessment", studentAssessmentService.openAssessment(studentId, id));
        model.addAttribute("token", studentAssessmentService.newToken());
        return "student-assessment-take";
    }

    // answers arrive as answer_<questionId>=A..D next to the token
    @PostMapping("/student/assessments/{id}")
    public String submit(@PathVariable Long id, @RequestParam String token,
            @RequestParam Map<String, String> answers, Authentication authentication,
            RedirectAttributes redirect) {
        try {
            QuizAttempt attempt = studentAssessmentService.submit(StudentPrincipal.idOf(authentication), id, token, answers);
            return "redirect:/student/assessment/" + attempt.getId() + "/result";
        } catch (IllegalStateException refused) {
            redirect.addFlashAttribute("error", refused.getMessage());
            return "redirect:/student/assessments";
        }
    }

    // Old links from the dashboard and subject pages.
    @GetMapping("/student/quiz/diagnostic/{subjectId}")
    public String oldDiagnostic(@PathVariable Long subjectId) {
        return "redirect:/student/assessments#subject-" + subjectId;
    }
}
