package com.axsos.faheem.controllers;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.Collections;
import java.util.stream.Collectors;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.axsos.faheem.models.Question;
import com.axsos.faheem.models.QuizAttempt;
import com.axsos.faheem.repositories.AssessmentRepository;
import com.axsos.faheem.repositories.QuestionRepository;
import com.axsos.faheem.services.AssessmentReviewService;
import com.axsos.faheem.services.AssessmentSitting;
import com.axsos.faheem.services.AssessmentSubmissionService;
import com.axsos.faheem.services.StudentPrincipal;
import com.axsos.faheem.services.StudentRewardsService;

@Controller
public class AssessmentController {
    private static final String ACTIVE = "currentTimedAssessment";
    private final AssessmentSubmissionService assessments;
    private final AssessmentRepository tests;
    private final QuestionRepository questions;
    private final StudentRewardsService rewards;
    private final AssessmentReviewService reviews;

    public AssessmentController(AssessmentSubmissionService assessments, AssessmentRepository tests,
            QuestionRepository questions, StudentRewardsService rewards, AssessmentReviewService reviews) {
        this.assessments = assessments;
        this.tests = tests;
        this.questions = questions;
        this.rewards = rewards;
        this.reviews = reviews;
    }

    // Publish only subject assessments that the current student is allowed to open.
    @GetMapping("/student/assessments")
    public String subjects(Authentication auth, Model model) {
        Long student = StudentPrincipal.idOf(auth);
        model.addAttribute("subjects", assessments.getAssignedSubjects(student));
        var published = tests.findDistinctBySubjectStudentsIdAndPublishedTrueOrderByIdDesc(student);
        model.addAttribute("publishedTests", published.stream().collect(Collectors.groupingBy(test -> test.getSubject().getId())));
        // Best score on each assessment button, and the most XP one sitting can earn.
        var best = rewards.bestScores(student, published);
        model.addAttribute("bestScores", best.byAssessment());
        model.addAttribute("subjectBestScores", best.otherBySubject());
        model.addAttribute("maxXp", AssessmentSitting.QUESTION_COUNT * AssessmentSubmissionService.XP_PER_CORRECT);
        model.addAttribute("legacySubjects", questions.findLegacyAssessmentSubjectIds(student));
        // Newest results with the teacher's review: waiting, passed or not passed.
        model.addAttribute("recentAttempts", reviews.recentForStudent(student));
        return "assessmentSubjects";
    }

    @GetMapping("/student/assessment/start/{subjectId}")
    public String startSubject(@PathVariable Long subjectId, Authentication auth, HttpSession session, RedirectAttributes redirect) {
        Long student = StudentPrincipal.idOf(auth);
        var subject = assessments.getAssignedSubjects(student).stream().filter(item -> item.getId().equals(subjectId))
                .findFirst().orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Subject not found."));
        return start(session, student, subjectId, subject.getName() + " assessment",
                "/student/assessment/start/" + subjectId, List.of(), redirect);
    }

    @GetMapping("/student/assessment/test/{id}")
    public String startTest(@PathVariable Long id, Authentication auth, HttpSession session, RedirectAttributes redirect) {
        Long student = StudentPrincipal.idOf(auth);
        var test = tests.findDistinctByIdAndSubjectStudentsIdAndPublishedTrue(id, student)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Assessment not found."));
        return start(session, student, test.getSubject().getId(), test.getTitle(),
                "/student/assessment/test/" + id, test.getQuestions(), redirect);
    }

    // A retry after abandonment excludes the previous set. Draft questions never enter the pool.
    private String start(HttpSession session, Long student, Long subject, String title, String retryPath,
            List<Question> preferred, RedirectAttributes redirect) {
        synchronized (session) {
            var previous = (AssessmentSitting) session.getAttribute(ACTIVE);
            var now = Instant.now();
            if (previous != null && previous.studentId.equals(student) && !previous.finished() && !previous.abandoned(now)) {
                return sittingRedirect(previous);
            }
            var retry = previous != null && previous.studentId.equals(student) && previous.subjectId.equals(subject)
                    && previous.abandoned(now);
            var pool = new ArrayList<>(questions.findPublishedAndLegacyQuestions(subject));
            Collections.shuffle(pool);
            var candidates = new ArrayList<>(preferred);
            candidates.addAll(pool);
            var excluded = new HashSet<>(retry ? previous.questions : List.of());
            var excludedPrompts = new HashSet<String>();
            if (retry) {
                for (var old : questions.findAllById(previous.questions)) excludedPrompts.add(normalized(old));
            }
            var chosen = new LinkedHashMap<String, Long>();
            for (Question question : candidates) {
                String prompt = normalized(question);
                if (!excluded.contains(question.getId()) && !excludedPrompts.contains(prompt)) {
                    chosen.putIfAbsent(prompt, question.getId());
                }
                if (chosen.size() == AssessmentSitting.QUESTION_COUNT) break;
            }
            if (chosen.size() < AssessmentSitting.QUESTION_COUNT) {
                redirect.addFlashAttribute("error", retry
                        ? "This subject needs 10 different published questions before you can retry."
                        : "This subject needs at least 10 distinct published questions to start an assessment.");
                return "redirect:/student/assessments";
            }
            var sitting = new AssessmentSitting(UUID.randomUUID().toString(), student, subject, title, retryPath,
                    new ArrayList<>(chosen.values()), now);
            session.setAttribute(ACTIVE, sitting);
            return sittingRedirect(sitting);
        }
    }

    // Serve a single question so later questions and their timers stay on the server.
    @GetMapping("/student/assessment/session/{token}")
    public String show(@PathVariable String token, Authentication auth, HttpSession session, Model model) {
        synchronized (session) {
            var sitting = current(session, auth, token);
            var now = Instant.now();
            if (sitting.finished()) return resultRedirect(grade(sitting));
            model.addAttribute("assessmentTitle", sitting.title);
            model.addAttribute("retryPath", sitting.retryPath);
            model.addAttribute("ended", sitting.abandoned(now));
            if (!sitting.abandoned(now)) {
                model.addAttribute("submissionToken", token);
                model.addAttribute("index", sitting.index());
                model.addAttribute("questionCount", AssessmentSitting.QUESTION_COUNT);
                model.addAttribute("question", questions.findById(sitting.questions.get(sitting.index())).orElseThrow());
                model.addAttribute("questionMillis", sitting.questionMillis(now));
                model.addAttribute("warningMillis", sitting.warningMillis(now));
            }
            return "assessment";
        }
    }

    @PostMapping(value = "/student/assessment/session/{token}/answer", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public String answer(@PathVariable String token, @RequestParam int index, @RequestParam(required = false) String answer,
            Authentication auth, HttpSession session) {
        synchronized (session) {
            var sitting = current(session, auth, token);
            sitting.accept(index, answer, Instant.now());
            return sitting.finished() ? resultRedirect(grade(sitting)) : sittingRedirect(sitting);
        }
    }

    @GetMapping("/student/assessment/session/{token}/state")
    @ResponseBody
    public SittingState state(@PathVariable String token, Authentication auth, HttpSession session) {
        synchronized (session) {
            return state(current(session, auth, token), Instant.now());
        }
    }

    @PostMapping(value = "/student/assessment/session/{token}/answer", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public SittingState answerJson(@PathVariable String token, @RequestBody Answer answer,
            Authentication auth, HttpSession session) {
        synchronized (session) {
            var sitting = current(session, auth, token);
            if (answer.index() == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Question index is required.");
            var now = Instant.now();
            sitting.accept(answer.index(), answer.answer(), now);
            return state(sitting, now);
        }
    }

    private SittingState state(AssessmentSitting sitting, Instant now) {
        if (sitting.finished()) {
            var result = grade(sitting);
            return new SittingState(null, new Outcome(result.getId(), result.getScore(), result.getCorrectAnswers(),
                    result.getTotalQuestions(), result.getXpEarned()), false);
        }
        if (sitting.abandoned(now)) return new SittingState(null, null, true);
        var question = questions.findById(sitting.questions.get(sitting.index())).orElseThrow();
        return new SittingState(new CurrentQuestion(sitting.index(), sitting.questions.size(), question.getQuestionText(),
                List.of(question.getOptionA(), question.getOptionB(), question.getOptionC(), question.getOptionD()),
                sitting.questionMillis(now), sitting.warningMillis(now)), null, false);
    }

    // Presence signals start or cancel the server's fixed warning window.
    @PostMapping("/student/assessment/session/{token}/presence")
    @ResponseBody
    public Presence presence(@PathVariable String token, @RequestParam boolean away, Authentication auth, HttpSession session) {
        synchronized (session) {
            var sitting = current(session, auth, token);
            var now = Instant.now();
            sitting.presence(away, now);
            return new Presence(sitting.abandoned(now), sitting.warningMillis(now));
        }
    }

    private AssessmentSitting current(HttpSession session, Authentication auth, String token) {
        var sitting = (AssessmentSitting) session.getAttribute(ACTIVE);
        if (sitting == null || !sitting.token.equals(token) || !sitting.studentId.equals(StudentPrincipal.idOf(auth))) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Assessment session not found.");
        }
        return sitting;
    }

    private String sittingRedirect(AssessmentSitting sitting) {
        return "redirect:/student/assessment/session/" + sitting.token;
    }

    private QuizAttempt grade(AssessmentSitting sitting) {
        return assessments.submitAssessment(sitting.subjectId, sitting.studentId, sitting.token,
                sitting.questions, sitting.answers());
    }

    private String resultRedirect(QuizAttempt result) {
        return "redirect:/student/assessment/" + result.getId() + "/result";
    }

    private String normalized(Question question) { return question.getQuestionText().strip().toLowerCase(Locale.ROOT); }
    public record Presence(boolean abandoned, long warningMillis) {}
    public record Answer(Integer index, String answer) {}
    public record CurrentQuestion(int index, int count, String prompt, List<String> choices,
            long questionMillis, long warningMillis) {}
    public record Outcome(Long id, int score, int correctAnswers, int totalQuestions, int xpEarned) {}
    public record SittingState(CurrentQuestion question, Outcome outcome, boolean abandoned) {}
}
