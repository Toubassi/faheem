package com.axsos.faheem.controllers;

import java.security.Principal;
import java.util.List;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.axsos.faheem.models.Assessment;
import com.axsos.faheem.services.TeacherAssessmentService;
import com.axsos.faheem.services.TeacherAssessmentService.DraftQuestion;
import com.axsos.faheem.services.TeacherService;

/**
 * The teacher's assessments: the list, a new one (written by hand or
 * drafted by Gemini), edit and delete. Any number of questions.
 */
@Controller
@RequestMapping("/teacher/assessments")
public class TeacherAssessmentController {

    private final TeacherAssessmentService teacherAssessmentService;
    private final TeacherService teacherService;

    public TeacherAssessmentController(TeacherAssessmentService teacherAssessmentService, TeacherService teacherService) {
        this.teacherAssessmentService = teacherAssessmentService;
        this.teacherService = teacherService;
    }

    @GetMapping
    public String list(Principal principal, Model model) {
        Long teacherId = teacherService.currentId(principal);
        model.addAttribute("rows", teacherAssessmentService.rowsFor(teacherId));
        model.addAttribute("subjects", teacherAssessmentService.subjectsOf(teacherId));
        return "teacher-assessments";
    }

    @GetMapping("/new")
    public String newForm(Principal principal, @RequestParam(required = false) Long subjectId, Model model) {
        return showNewForm(teacherService.currentId(principal), subjectId, "", List.of(), model);
    }

    @PostMapping("/manual")
    public String createManual(Principal principal, @RequestParam(required = false) Long subjectId,
            @RequestParam(defaultValue = "") String title, HttpServletRequest request, Model model,
            RedirectAttributes redirect) {
        Long teacherId = teacherService.currentId(principal);
        // The question rows repeat the same field names, so they are read from the whole form.
        List<DraftQuestion> rows = TeacherAssessmentService.rowsFromForm(request.getParameterMap());
        try {
            if (subjectId == null) throw new IllegalArgumentException("Pick a subject.");
            teacherAssessmentService.createManual(teacherId, subjectId, title, rows);
            redirect.addFlashAttribute("status", "Assessment published.");
            return "redirect:/teacher/assessments";
        } catch (IllegalArgumentException problem) {
            // Shown again with what the teacher typed, so nothing is lost.
            model.addAttribute("error", problem.getMessage());
            return showNewForm(teacherId, subjectId, title, rows, model);
        }
    }

    @PostMapping("/generate")
    public String generate(Principal principal, @RequestParam(required = false) Long subjectId,
            @RequestParam(defaultValue = "") String title, @RequestParam(defaultValue = "10") int count,
            RedirectAttributes redirect) {
        try {
            if (subjectId == null) throw new IllegalArgumentException("Pick a subject.");
            Assessment draft = teacherAssessmentService.generate(teacherService.currentId(principal), subjectId, title, count);
            redirect.addFlashAttribute("status", "Check this AI draft, then publish it.");
            return "redirect:/teacher/assessments/" + draft.getId();
        } catch (IllegalArgumentException problem) {
            redirect.addFlashAttribute("error", problem.getMessage());
        } catch (ResponseStatusException geminiProblem) {
            if (!geminiProblem.getStatusCode().is5xxServerError()) throw geminiProblem;
            redirect.addFlashAttribute("error", geminiProblem.getReason());
        }
        if (subjectId != null) redirect.addAttribute("subjectId", subjectId);
        return "redirect:/teacher/assessments/new";
    }

    @GetMapping("/{id}")
    public String edit(@PathVariable Long id, Principal principal, Model model) {
        Assessment assessment = teacherAssessmentService.ownedAssessment(teacherService.currentId(principal), id);
        return showEditForm(assessment, assessment.getTitle(), teacherAssessmentService.rowsOf(assessment), model);
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, Principal principal, @RequestParam(defaultValue = "") String title,
            @RequestParam(defaultValue = "false") boolean publish, @RequestParam(defaultValue = "false") boolean confirmed,
            HttpServletRequest request, Model model, RedirectAttributes redirect) {
        Long teacherId = teacherService.currentId(principal);
        List<DraftQuestion> rows = TeacherAssessmentService.rowsFromForm(request.getParameterMap());
        try {
            teacherAssessmentService.update(teacherId, id, title, rows, publish, confirmed);
            redirect.addFlashAttribute("status", publish ? "Assessment published." : "Assessment saved.");
            return "redirect:/teacher/assessments";
        } catch (IllegalArgumentException problem) {
            model.addAttribute("error", problem.getMessage());
            return showEditForm(teacherAssessmentService.ownedAssessment(teacherId, id), title, rows, model);
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
        try {
            teacherAssessmentService.delete(teacherService.currentId(principal), id);
            redirect.addFlashAttribute("status", "Assessment deleted.");
        } catch (IllegalArgumentException problem) {
            redirect.addFlashAttribute("error", problem.getMessage());
        }
        return "redirect:/teacher/assessments";
    }

    private String showNewForm(Long teacherId, Long subjectId, String title, List<DraftQuestion> rows, Model model) {
        model.addAttribute("subjects", teacherAssessmentService.subjectsOf(teacherId));
        model.addAttribute("curriculumBySubject", teacherAssessmentService.curriculumBySubject(teacherId));
        model.addAttribute("geminiConfigured", teacherAssessmentService.geminiConfigured());
        model.addAttribute("selectedSubjectId", subjectId);
        model.addAttribute("title", title);
        model.addAttribute("rows", rows.isEmpty() ? List.of(new DraftQuestion("", "", "", "", "", "A", "")) : rows);
        return "teacher-assessment-new";
    }

    private String showEditForm(Assessment assessment, String title, List<DraftQuestion> rows, Model model) {
        model.addAttribute("assessment", assessment);
        model.addAttribute("locked", teacherAssessmentService.isLocked(assessment.getId()));
        model.addAttribute("title", title);
        model.addAttribute("rows", rows);
        return "teacher-assessment-edit";
    }
}
