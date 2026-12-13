package com.axsos.faheem.controllers;

import java.security.Principal;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.axsos.faheem.services.LearningPathService;
import com.axsos.faheem.services.TeacherService;

/**
 * Learning Paths: a teacher picks one of their students and puts one or
 * more of their own subjects in order. Saving again edits the path.
 */
@Controller
@RequestMapping("/teacher/learning-paths")
public class TeacherLearningPathController {

    private final TeacherService teacherService;
    private final LearningPathService learningPathService;

    public TeacherLearningPathController(TeacherService teacherService, LearningPathService learningPathService) {
        this.teacherService = teacherService;
        this.learningPathService = learningPathService;
    }

    @GetMapping
    public String page(Principal principal, @RequestParam(required = false) Long studentId, Model model) {
        model.addAllAttributes(learningPathService.teacherPage(teacherService.currentId(principal), studentId));
        return "teacher-learning-paths";
    }

    @PostMapping
    public String save(Principal principal, @RequestParam Long studentId, @RequestParam Map<String, String> fields,
            RedirectAttributes redirect) {
        try {
            learningPathService.save(teacherService.currentId(principal), studentId,
                    learningPathService.orderFromForm(fields));
            redirect.addFlashAttribute("status", "Learning path saved.");
            return "redirect:/teacher/learning-paths";
        } catch (IllegalArgumentException problem) {
            redirect.addFlashAttribute("error", problem.getMessage());
            redirect.addAttribute("studentId", studentId);
            return "redirect:/teacher/learning-paths";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(Principal principal, @PathVariable Long id, RedirectAttributes redirect) {
        learningPathService.delete(teacherService.currentId(principal), id);
        redirect.addFlashAttribute("status", "Learning path deleted.");
        return "redirect:/teacher/learning-paths";
    }

    // Old link from the student details page.
    @GetMapping("/student/{studentId}")
    public String forStudent(@PathVariable Long studentId) {
        return "redirect:/teacher/learning-paths?studentId=" + studentId;
    }
}
