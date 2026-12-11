package com.axsos.faheem.controllers;

import java.io.Serializable;
import java.util.List;
import java.util.UUID;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.WebUtils;

import com.axsos.faheem.repositories.SubjectRepository;
import com.axsos.faheem.repositories.TopicRepository;
import com.axsos.faheem.services.LearningPathService;
import com.axsos.faheem.services.LearningPathService.PracticeQuestion;
import com.axsos.faheem.services.StudentActivityService;
import com.axsos.faheem.services.StudentPrincipal;

@Controller
@RequestMapping("/student/practice")
public class PracticeController {
    private static final String PRACTICE = "practice:";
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
    public String next(@PathVariable Long topicId, @RequestParam(defaultValue = "false") boolean restart,
            @RequestHeader(name = "X-Requested-With", defaultValue = "") String requestedWith,
            Authentication auth, HttpSession session, Model model) {
        Long studentId = StudentPrincipal.idOf(auth);
        var topic = paths.practiceTopic(studentId, topicId);
        model.addAttribute("topic", topic);
        model.addAttribute("subject", topic.getSubject());
        String key = PRACTICE + studentId + ":" + topicId;
        synchronized (WebUtils.getSessionMutex(session)) {
            var run = (PracticeRun) session.getAttribute(key);
            if (run == null || (restart && run.finished())) {
                try {
                    var batch = paths.practiceQuestions(topic);
                    if (!batch.isEmpty()) {
                        run = new PracticeRun(UUID.randomUUID().toString(), batch, 0);
                        session.setAttribute(key, run);
                    } else {
                        model.addAttribute("message", "There are no practice questions for this topic yet.");
                    }
                } catch (ResponseStatusException exception) {
                    if (!exception.getStatusCode().is5xxServerError()) throw exception;
                    model.addAttribute("message", exception.getReason());
                }
            }
            if (run != null) {
                model.addAttribute("finished", run.finished());
                model.addAttribute("questionCount", run.questions().size());
                if (!run.finished()) {
                    model.addAttribute("practice", run.questions().get(run.index()));
                    model.addAttribute("practiceToken", run.token());
                    model.addAttribute("questionNumber", run.index() + 1);
                }
            }
        }
        return view(requestedWith);
    }

    @PostMapping("/topic/{topicId}")
    public String answer(@PathVariable Long topicId, @RequestParam String token, @RequestParam int choice,
            @RequestHeader(name = "X-Requested-With", defaultValue = "") String requestedWith,
            Authentication auth, HttpSession session, Model model) {
        Long studentId = StudentPrincipal.idOf(auth);
        var topic = paths.practiceTopic(studentId, topicId);
        model.addAttribute("topic", topic);
        model.addAttribute("subject", topic.getSubject());
        String key = PRACTICE + studentId + ":" + topicId;
        // Advancing the token and awarding XP share the session lock.
        synchronized (WebUtils.getSessionMutex(session)) {
            var run = (PracticeRun) session.getAttribute(key);
            if (run == null || run.finished() || !run.token().equals(token) || choice < 0 || choice >= 4) {
                model.addAttribute("message", "This question has already changed. Continue to the current question.");
                return view(requestedWith);
            }
            var question = run.questions().get(run.index());
            boolean correct = choice == question.correctIndex();
            int xp = activity.completePractice(studentId, topic, correct);
            var next = new PracticeRun(run.id(), run.questions(), run.index() + 1);
            session.setAttribute(key, next);
            model.addAttribute("practice", question);
            model.addAttribute("questionNumber", next.index());
            model.addAttribute("questionCount", run.questions().size());
            model.addAttribute("answered", true);
            model.addAttribute("correct", correct);
            model.addAttribute("xpEarned", xp);
            model.addAttribute("finished", next.finished());
        }
        return view(requestedWith);
    }

    private String view(String requestedWith) {
        return "XMLHttpRequest".equals(requestedWith) ? "student-practice-panel" : "student-practice";
    }

    private record PracticeRun(String id, List<PracticeQuestion> questions, int index) implements Serializable {
        boolean finished() { return index >= questions.size(); }
        String token() { return id + ":" + index; }
    }
}
