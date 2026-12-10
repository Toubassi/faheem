package com.axsos.faheem.controllers;

import java.util.Map;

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
import com.axsos.faheem.services.StudentPrincipal;
import com.axsos.faheem.services.TutorService;

@Controller
@RequestMapping("/student/tutor")
public class TutorController {
    private final TutorService tutor;
    private final StudentRepository students;
    private final SubjectRepository subjects;
    private final TopicRepository topics;

    public TutorController(TutorService tutor, StudentRepository students, SubjectRepository subjects, TopicRepository topics) {
        this.tutor = tutor;
        this.students = students;
        this.subjects = subjects;
        this.topics = topics;
    }

    @GetMapping
    public String tutor(Authentication authentication, @RequestParam(required = false) Long subjectId,
            @RequestParam(required = false) Long topicId, Model model) {
        Long studentId = StudentPrincipal.idOf(authentication);
        if (!students.existsById(studentId)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found.");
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
            model.addAttribute("history", tutor.history(studentId, topicId));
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

    // The chat script receives JSON while the regular form remains usable without JavaScript.
    @PostMapping("/messages")
    @ResponseBody
    public ResponseEntity<?> sendMessage(Authentication authentication, @RequestParam Long topicId,
            @RequestParam String message) {
        try {
            var turn = tutor.ask(StudentPrincipal.idOf(authentication), topicId, message);
            return ResponseEntity.ok(Map.of("prompt", turn.getPrompt(), "reply", turn.getReply()));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().body(Map.of("error", exception.getMessage()));
        } catch (ResponseStatusException exception) {
            return ResponseEntity.status(exception.getStatusCode()).body(Map.of("error", exception.getReason()));
        }
    }
}
