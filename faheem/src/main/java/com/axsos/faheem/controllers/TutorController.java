package com.axsos.faheem.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.axsos.faheem.repositories.StudentRepository;
import com.axsos.faheem.repositories.SubjectRepository;
import com.axsos.faheem.repositories.TopicRepository;
import com.axsos.faheem.services.AiText;
import com.axsos.faheem.models.ShopItem;
import com.axsos.faheem.services.StudentPrincipal;
import com.axsos.faheem.services.StudentRewardsService;
import com.axsos.faheem.services.TutorService;

@Controller
@RequestMapping("/student/tutor")
public class TutorController {
    private final TutorService tutor;
    private final StudentRepository students;
    private final SubjectRepository subjects;
    private final TopicRepository topics;
    private final StudentRewardsService rewards;

    public TutorController(TutorService tutor, StudentRepository students, SubjectRepository subjects, TopicRepository topics,
            StudentRewardsService rewards) {
        this.rewards = rewards;
        this.tutor = tutor;
        this.students = students;
        this.subjects = subjects;
        this.topics = topics;
    }

    @GetMapping
    public String tutor(Authentication authentication, @RequestParam(required = false) Long subjectId,
            @RequestParam(required = false) Long topicId, Model model) {
        Long studentId = StudentPrincipal.idOf(authentication);
        var student = students.findById(studentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found."));
        // The skin the tutor wears (null = classic) and the ones the student can switch to.
        model.addAttribute("skin", ShopItem.fromCode(student.getTutorSkin()));
        model.addAttribute("ownedSkins", java.util.Arrays.stream(ShopItem.values())
                .filter(rewards.ownedSkins(studentId)::contains).toList());
        var assigned = subjects.findByStudentsIdOrderByNameAsc(studentId);
        model.addAttribute("subjects", assigned);
        model.addAttribute("geminiConfigured", tutor.configured());
        if (subjectId == null) return "student-tutor";
        var subject = assigned.stream().filter(item -> item.getId().equals(subjectId)).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Subject not found."));
        var availableTopics = topics.findBySubjectIdOrderByIdAsc(subjectId);
        model.addAttribute("subject", subject);
        model.addAttribute("topics", availableTopics);
        if (topicId != null) {
            var topic = availableTopics.stream().filter(item -> item.getId().equals(topicId)).findFirst()
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Topic not found."));
            model.addAttribute("topic", topic);
            model.addAttribute("history", tutor.history(studentId, topicId).stream()
                    .map(turn -> new ChatMessage(turn.getPrompt(), AiText.readable(turn.getReply()), null)).toList());
        }
        return "student-tutor";
    }

    @PostMapping
    public String ask(Authentication authentication, @RequestParam Long topicId, @RequestParam String message,
            RedirectAttributes redirect) {
        Long studentId = StudentPrincipal.idOf(authentication);
        var topic = tutor.accessibleTopic(studentId, topicId);
        try {
            tutor.ask(studentId, topicId, message);
        } catch (IllegalArgumentException exception) {
            redirect.addFlashAttribute("error", exception.getMessage());
            redirect.addFlashAttribute("draft", message);
        } catch (ResponseStatusException exception) {
            if (!exception.getStatusCode().is5xxServerError()) throw exception;
            redirect.addFlashAttribute("error", exception.getReason());
            redirect.addFlashAttribute("draft", message);
        }
        redirect.addAttribute("subjectId", topic.getSubject().getId());
        redirect.addAttribute("topicId", topicId);
        return "redirect:/student/tutor";
    }

    @PostMapping("/message")
    @ResponseBody
    public ResponseEntity<ChatMessage> sendMessage(Authentication authentication, @RequestParam Long topicId,
            @RequestParam String message) {
        try {
            var turn = tutor.ask(StudentPrincipal.idOf(authentication), topicId, message);
            return ResponseEntity.ok(new ChatMessage(turn.getPrompt(), turn.getReply(), null));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().body(new ChatMessage(null, null, exception.getMessage()));
        } catch (ResponseStatusException exception) {
            return ResponseEntity.status(exception.getStatusCode()).body(new ChatMessage(null, null, exception.getReason()));
        }
    }

    public record ChatMessage(String prompt, String reply, String error) {}
}
