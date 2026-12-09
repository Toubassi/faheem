package com.axsos.faheem.controllers;

import java.io.Serializable;
import java.util.UUID;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.axsos.faheem.repositories.SubjectRepository;
import com.axsos.faheem.repositories.TopicRepository;
import com.axsos.faheem.services.LearningPathService;
import com.axsos.faheem.services.OpenTriviaService.PracticeQuestion;
import com.axsos.faheem.services.StudentPrincipal;
import com.axsos.faheem.services.StudentActivityService;

@Controller
@RequestMapping("/student/practice")
public class PracticeController {
    private static final String PRACTICE = "currentPracticeQuestion";
    private final LearningPathService paths;
    private final SubjectRepository subjects;
    private final TopicRepository topics;
    private final StudentActivityService activity;

    public PracticeController(LearningPathService paths, SubjectRepository subjects, TopicRepository topics,
            StudentActivityService activity) {
        this.paths = paths;
        this.subjects = subjects;
        this.topics = topics;
        this.activity = activity;
    }

    @GetMapping("/subject/{subjectId}")
    public String subject(@PathVariable Long subjectId, Authentication auth, Model model) {
        var subject = subjects.findDistinctByIdAndStudentsId(subjectId, StudentPrincipal.idOf(auth))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Subject not found."));
        model.addAttribute("subject", subject);
        model.addAttribute("topics", topics.findBySubjectIdOrderByIdAsc(subjectId));
        return "student-practice";
    }

    @GetMapping("/topic/{topicId}")
    public String next(@PathVariable Long topicId, Authentication auth, HttpSession session, Model model) {
        Long studentId = StudentPrincipal.idOf(auth);
        var topic = paths.practiceTopic(studentId, topicId);
        model.addAttribute("topic", topic);
        model.addAttribute("subject", topic.getSubject());
        // Provider errors stay on the practice page and never fall back to unrelated questions.
        java.util.Optional<PracticeQuestion> question;
        try {
            question = paths.practiceQuestion(topic);
        } catch (ResponseStatusException exception) {
            if (!exception.getStatusCode().is5xxServerError()) throw exception;
            model.addAttribute("message", exception.getReason());
            session.removeAttribute(PRACTICE);
            return "student-practice";
        }
        if (question.isPresent()) {
            var sitting = new PracticeSitting(studentId, topicId, UUID.randomUUID().toString(), question.get());
            session.setAttribute(PRACTICE, sitting);
            model.addAttribute("practice", sitting.question());
            model.addAttribute("practiceToken", sitting.token());
        } else {
            session.removeAttribute(PRACTICE);
        }
        return "student-practice";
    }

    @PostMapping("/topic/{topicId}")
    public String answer(@PathVariable Long topicId, @RequestParam String token, @RequestParam int choice,
            Authentication auth, HttpSession session, Model model) {
        Long studentId = StudentPrincipal.idOf(auth);
        var topic = paths.practiceTopic(studentId, topicId);
        model.addAttribute("topic", topic);
        model.addAttribute("subject", topic.getSubject());
        // Consume the token under the session lock so duplicate requests cannot award XP twice.
        synchronized (session) {
            var sitting = (PracticeSitting) session.getAttribute(PRACTICE);
            if (sitting == null || !sitting.studentId().equals(studentId) || !sitting.topicId().equals(topicId)
                    || !sitting.token().equals(token) || choice < 0 || choice >= sitting.question().choices().size()) {
                model.addAttribute("message", "This question has expired. Open another question to continue.");
                return "student-practice";
            }
            boolean correct = choice == sitting.question().correctIndex();
            int xp = activity.completePractice(studentId, topic, correct, sitting.question().topicAligned());
            session.removeAttribute(PRACTICE);
            model.addAttribute("practice", sitting.question());
            model.addAttribute("answered", true);
            model.addAttribute("correct", correct);
            model.addAttribute("xpEarned", xp);
        }
        return "student-practice";
    }

    private record PracticeSitting(Long studentId, Long topicId, String token, PracticeQuestion question) implements Serializable {}
}
