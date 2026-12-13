package com.axsos.faheem.controllers;

import java.io.Serializable;
import java.util.ArrayList;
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
import com.axsos.faheem.services.StudentRewardsService;

@Controller
@RequestMapping("/student/practice")
public class PracticeController {
    private static final String PRACTICE = "practice:";
    private final LearningPathService paths;
    private final SubjectRepository subjects;
    private final TopicRepository topics;
    private final StudentActivityService activity;
    private final StudentRewardsService rewards;

    public PracticeController(LearningPathService paths, SubjectRepository subjects, TopicRepository topics,
            StudentActivityService activity, StudentRewardsService rewards) {
        this.paths = paths;
        this.subjects = subjects;
        this.topics = topics;
        this.activity = activity;
        this.rewards = rewards;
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
                        run = new PracticeRun(UUID.randomUUID().toString(), batch, List.of());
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
                if (run.finished()) addResults(run, model);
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
            var picks = new ArrayList<>(run.picks());
            picks.add(choice);
            var next = new PracticeRun(run.id(), run.questions(), List.copyOf(picks));
            session.setAttribute(key, next);
            model.addAttribute("practice", question);
            model.addAttribute("questionNumber", next.index());
            model.addAttribute("questionCount", run.questions().size());
            model.addAttribute("answered", true);
            model.addAttribute("correct", correct);
            model.addAttribute("xpEarned", xp);
            model.addAttribute("finished", next.finished());
            if (next.finished()) addResults(next, model);
        }
        return view(requestedWith);
    }

    // After the last question: the student sends the questions they think
    // are wrong to the teacher (review), or just continues. Either way the
    // set is cleared and they go back to their learning path.
    @PostMapping("/topic/{topicId}/finish")
    public String finish(@PathVariable Long topicId, @RequestParam(defaultValue = "continue") String action,
            @RequestParam(name = "report", required = false) List<Integer> report,
            @RequestParam(defaultValue = "") String from, Authentication auth, HttpSession session,
            org.springframework.web.servlet.mvc.support.RedirectAttributes redirect) {
        Long studentId = StudentPrincipal.idOf(auth);
        var topic = paths.practiceTopic(studentId, topicId);
        String key = PRACTICE + studentId + ":" + topicId;
        synchronized (WebUtils.getSessionMutex(session)) {
            var run = (PracticeRun) session.getAttribute(key);
            if (run != null && run.finished()) {
                if ("review".equals(action) && report != null && !report.isEmpty()) {
                    var flagged = new ArrayList<String[]>();
                    for (int index : report.stream().distinct().toList()) {
                        if (index < 0 || index >= run.questions().size()) continue;
                        var question = run.questions().get(index);
                        flagged.add(new String[] { question.text(), question.choices().get(run.picks().get(index)),
                                question.choices().get(question.correctIndex()) });
                    }
                    int sent = rewards.report(studentId, topic, flagged);
                    redirect.addFlashAttribute("status", sent == 1 ? "1 question was sent to your teacher to check. Thank you!"
                            : sent + " questions were sent to your teacher to check. Thank you!");
                } else if ("review".equals(action)) {
                    redirect.addFlashAttribute("status", "Tick the questions you think are wrong, then press Send for review.");
                    redirect.addAttribute("subjectId", topic.getSubject().getId());
                    if ("subjects".equals(from)) redirect.addAttribute("from", from);
                    return "redirect:/student/practice/topic/" + topicId;
                }
                session.removeAttribute(key);
            }
        }
        // Started from a subject page: go back there, not to the learning path.
        if ("subjects".equals(from)) return "redirect:/student/subjects/" + topic.getSubject().getId();
        redirect.addAttribute("subjectId", topic.getSubject().getId());
        return "redirect:/student/learning-path";
    }

    // The results list: every question with the student's answer and the right one.
    private void addResults(PracticeRun run, Model model) {
        var results = new ArrayList<Result>();
        for (int i = 0; i < run.questions().size(); i++) {
            var question = run.questions().get(i);
            int pick = run.picks().get(i);
            results.add(new Result(question.text(), question.choices().get(pick),
                    question.choices().get(question.correctIndex()), pick == question.correctIndex()));
        }
        model.addAttribute("results", results);
        model.addAttribute("rightCount", results.stream().filter(Result::correct).count());
    }

    public record Result(String question, String answer, String correctAnswer, boolean correct) {}

    private String view(String requestedWith) {
        return "XMLHttpRequest".equals(requestedWith) ? "student-practice-panel" : "student-practice";
    }

    // picks holds the answer chosen for each question so far, so the
    // finished set can show the student's answers next to the right ones.
    private record PracticeRun(String id, List<PracticeQuestion> questions, List<Integer> picks) implements Serializable {
        int index() { return picks.size(); }
        boolean finished() { return index() >= questions.size(); }
        String token() { return id + ":" + index(); }
    }
}
