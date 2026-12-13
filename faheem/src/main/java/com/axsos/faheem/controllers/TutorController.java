package com.axsos.faheem.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.axsos.faheem.config.StudentPrincipal;
import com.axsos.faheem.models.Tutor;
import com.axsos.faheem.services.AiTextService;
import com.axsos.faheem.services.StudentRewardsService;
import com.axsos.faheem.services.TutorService;

/**
 * The AI tutor chat, one conversation per subject.
 */
@Controller
@RequestMapping("/student/tutor")
public class TutorController {

    private final TutorService tutorService;
    private final StudentRewardsService rewardsService;

    public TutorController(TutorService tutorService, StudentRewardsService rewardsService) {
        this.tutorService = tutorService;
        this.rewardsService = rewardsService;
    }

    @GetMapping
    public String tutor(Authentication authentication, @RequestParam(required = false) Long subjectId, Model model) {
        Long studentId = StudentPrincipal.idOf(authentication);
        // The tutor, its look and picture, and the tutors and skins to switch to.
        model.addAttribute("look", rewardsService.tutorLook(studentId));
        model.addAttribute("tutors", List.of(Tutor.values()));
        model.addAttribute("subjects", tutorService.subjectsOf(studentId));
        model.addAttribute("geminiConfigured", tutorService.configured());
        if (subjectId != null) {
            model.addAttribute("subject", tutorService.accessibleSubject(studentId, subjectId));
            model.addAttribute("history", tutorService.history(studentId, subjectId).stream()
                    .map(turn -> new ChatMessage(turn.getPrompt(), AiTextService.readable(turn.getReply()), null))
                    .toList());
        }
        return "student-tutor";
    }

    // Used only when JavaScript is off: a normal form post, then back to the chat.
    @PostMapping
    public String ask(Authentication authentication, @RequestParam Long subjectId, @RequestParam String message,
            RedirectAttributes redirect) {
        try {
            tutorService.ask(StudentPrincipal.idOf(authentication), subjectId, message);
        } catch (IllegalArgumentException exception) {
            redirect.addFlashAttribute("error", exception.getMessage());
        } catch (ResponseStatusException exception) {
            if (!exception.getStatusCode().is5xxServerError()) throw exception;
            redirect.addFlashAttribute("error", exception.getReason());
        }
        redirect.addAttribute("subjectId", subjectId);
        return "redirect:/student/tutor";
    }

    // OUTSIDE THE BASICS: ResponseEntity + @ResponseBody send JSON back to student-tutor.js.
    @PostMapping("/message")
    @ResponseBody
    public ResponseEntity<ChatMessage> sendMessage(Authentication authentication, @RequestParam Long subjectId,
            @RequestParam String message) {
        try {
            var turn = tutorService.ask(StudentPrincipal.idOf(authentication), subjectId, message);
            return ResponseEntity.ok(new ChatMessage(turn.getPrompt(), AiTextService.readable(turn.getReply()), null));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().body(new ChatMessage(null, null, exception.getMessage()));
        } catch (ResponseStatusException exception) {
            return ResponseEntity.status(exception.getStatusCode()).body(new ChatMessage(null, null, exception.getReason()));
        }
    }

    public record ChatMessage(String prompt, String reply, String error) {}
}
