package com.axsos.faheem.controllers;

import java.security.Principal;
import java.util.List;
import java.util.stream.IntStream;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Controller;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.axsos.faheem.models.Difficulty;
import com.axsos.faheem.repositories.AssessmentRepository;
import com.axsos.faheem.repositories.CurriculumFileRepository;
import com.axsos.faheem.repositories.TeacherRepository;
import com.axsos.faheem.repositories.TopicRepository;
import com.axsos.faheem.services.CurriculumService;
import com.axsos.faheem.services.GeminiClient;
import com.axsos.faheem.services.TeacherAssessmentService;
import com.axsos.faheem.services.TeacherAssessmentService.AnswerChoices;
import com.axsos.faheem.services.TeacherAssessmentService.DraftQuestion;
import com.axsos.faheem.services.AssessmentSitting;

@Controller
@RequestMapping("/teacher/assessments")
public class TeacherAssessmentController {
    private final TeacherAssessmentService tests;
    private final TeacherRepository teachers;
    private final CurriculumService curriculum;
    private final TopicRepository topics;
    private final AssessmentRepository assessments;
    private final CurriculumFileRepository files;
    private final GeminiClient gemini;

    public TeacherAssessmentController(TeacherAssessmentService tests, TeacherRepository teachers,
            CurriculumService curriculum, TopicRepository topics, AssessmentRepository assessments,
            CurriculumFileRepository files, GeminiClient gemini) {
        this.tests = tests;
        this.teachers = teachers;
        this.curriculum = curriculum;
        this.topics = topics;
        this.assessments = assessments;
        this.files = files;
        this.gemini = gemini;
    }

    @GetMapping
    public String subjects(Principal principal, Model model) {
        model.addAttribute("subjects", teachers.findWithSubjectsByEmail(principal.getName()).orElseThrow().getSubjects());
        return "teacher-assessments";
    }

    @GetMapping("/subject/{subjectId}")
    public String forms(@PathVariable Long subjectId, @RequestParam(required = false) Long topicId,
            Principal principal, Model model) {
        String view = show(subjectId, teacherId(principal), model);
        if (topicId != null) {
            topics.findByIdAndSubjectId(topicId, subjectId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Topic not found."));
            model.addAttribute("selectedTopicId", topicId);
        }
        return view;
    }

    @PostMapping("/subject/{subjectId}/manual")
    public String manual(@PathVariable Long subjectId, Principal principal, @RequestParam Long topicId,
            @RequestParam String title, @RequestParam Difficulty difficulty, HttpServletRequest request,
            Model model, RedirectAttributes redirect) {
        Long teacherId = teacherId(principal);
        String[] stems = request.getParameterValues("question");
        int size = stems == null ? 0 : stems.length;
        List<DraftQuestion> rows = IntStream.range(0, Math.min(size, AssessmentSitting.QUESTION_COUNT)).mapToObj(i ->
                new DraftQuestion(stems[i], value(request, "a", i), value(request, "b", i), value(request, "c", i),
                        value(request, "d", i), value(request, "correct", i), value(request, "explanation", i))).toList();
        try {
            if (size > AssessmentSitting.QUESTION_COUNT) {
                throw new IllegalArgumentException("Add at most " + AssessmentSitting.QUESTION_COUNT + " questions.");
            }
            var result = tests.manual(teacherId, subjectId, topicId, title, difficulty, rows);
            redirect.addFlashAttribute("status", "Manual assessment published.");
            return "redirect:/teacher/assessments/" + result.getId();
        } catch (IllegalArgumentException exception) {
            model.addAttribute("error", exception.getMessage());
            model.addAttribute("manualRows", rows);
            model.addAttribute("manualTitle", title);
            model.addAttribute("manualTopicId", topicId);
            model.addAttribute("manualDifficulty", difficulty);
            return show(subjectId, teacherId, model);
        }
    }

    @PostMapping("/subject/{subjectId}/generate")
    public String generate(@PathVariable Long subjectId, Principal principal, @RequestParam Long topicId,
            @RequestParam String title, @RequestParam Difficulty difficulty, @RequestParam int count,
            RedirectAttributes redirect) {
        try {
            var result = tests.generate(teacherId(principal), subjectId, topicId, title, difficulty, count);
            redirect.addFlashAttribute("status", "Review this AI draft before publishing.");
            return "redirect:/teacher/assessments/" + result.getId();
        } catch (IllegalArgumentException exception) {
            redirect.addFlashAttribute("error", exception.getMessage());
        } catch (ResponseStatusException exception) {
            if (!exception.getStatusCode().is5xxServerError()) throw exception;
            redirect.addFlashAttribute("error", exception.getReason());
        }
        return "redirect:/teacher/assessments/subject/" + subjectId;
    }

    @GetMapping("/{id}")
    public String review(@PathVariable Long id, Principal principal, Model model) {
        model.addAttribute("assessment", tests.ownedAssessment(teacherId(principal), id));
        return "teacher-assessment-review";
    }

    @PostMapping("/{id}/publish")
    public String publish(@PathVariable Long id, Principal principal, @RequestParam(defaultValue = "false") boolean confirmed,
            HttpServletRequest request, Model model, RedirectAttributes redirect) {
        Long teacherId = teacherId(principal);
        String[] choices = request.getParameterValues("a");
        int count = choices == null ? 0 : choices.length;
        var answers = IntStream.range(0, count).mapToObj(index ->
                new AnswerChoices(choices[index], value(request, "b", index), value(request, "c", index),
                        value(request, "d", index), value(request, "correct", index), value(request, "explanation", index)))
                .toList();
        try {
            tests.publish(teacherId, id, confirmed, answers);
        } catch (IllegalArgumentException exception) {
            model.addAttribute("assessment", tests.ownedAssessment(teacherId, id));
            model.addAttribute("error", exception.getMessage());
            model.addAttribute("submittedAnswers", answers);
            return "teacher-assessment-review";
        }
        redirect.addFlashAttribute("status", "Assessment published.");
        return "redirect:/teacher/assessments/" + id;
    }

    private Long teacherId(Principal principal) {
        return teachers.findByEmail(principal.getName()).orElseThrow().getId();
    }

    private String show(Long subjectId, Long teacherId, Model model) {
        model.addAttribute("subject", curriculum.ownedSubject(teacherId, subjectId));
        model.addAttribute("topics", topics.findBySubjectIdOrderByIdAsc(subjectId));
        model.addAttribute("assessments", assessments.findBySubjectIdOrderByIdDesc(subjectId));
        model.addAttribute("hasCurriculum", files.countBySubjectId(subjectId) > 0);
        model.addAttribute("geminiConfigured", gemini.configured());
        model.addAttribute("difficulties", Difficulty.values());
        model.addAttribute("questionLimit", AssessmentSitting.QUESTION_COUNT);
        if (!model.containsAttribute("manualRows") || ((List<?>) model.getAttribute("manualRows")).isEmpty()) {
            model.addAttribute("manualRows", List.of(new DraftQuestion("", "", "", "", "", "A", "")));
        }
        return "teacher-assessments";
    }

    private String value(HttpServletRequest request, String name, int index) {
        String[] values = request.getParameterValues(name);
        return values == null || index >= values.length ? "" : values[index];
    }
}
