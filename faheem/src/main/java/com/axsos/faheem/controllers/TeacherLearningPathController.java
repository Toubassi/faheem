package com.axsos.faheem.controllers;

import java.security.Principal;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.axsos.faheem.repositories.TeacherRepository;
import com.axsos.faheem.services.StudentLearningPathService;

@Controller
@RequestMapping("/teacher/students/{studentId}/learning-path")
public class TeacherLearningPathController {
    private final TeacherRepository teachers;
    private final StudentLearningPathService paths;

    public TeacherLearningPathController(TeacherRepository teachers, StudentLearningPathService paths) {
        this.teachers = teachers;
        this.paths = paths;
    }

    @GetMapping
    public String form(Principal principal, @PathVariable Long studentId,
            @RequestParam(required = false) Long subjectId, Model model) {
        var assignment = paths.assignment(teacherId(principal), studentId, subjectId);
        model.addAttribute("student", assignment.student());
        model.addAttribute("subjects", assignment.subjects());
        model.addAttribute("subject", assignment.subject());
        model.addAttribute("topics", assignment.topics());
        model.addAttribute("order", assignment.order());
        return "teacher-learning-path";
    }

    @PostMapping
    public String assign(Principal principal, @PathVariable Long studentId, @RequestParam Long subjectId,
            @RequestParam Map<String, String> fields, RedirectAttributes redirect) {
        Long teacherId = teacherId(principal);
        try {
            var ordered = new TreeMap<Integer, Long>();
            for (var field : fields.entrySet()) {
                if (!field.getKey().startsWith("step_") || field.getValue().isBlank()) continue;
                int position = Integer.parseInt(field.getValue());
                Long topicId = Long.valueOf(field.getKey().substring("step_".length()));
                if (position < 1 || ordered.putIfAbsent(position, topicId) != null) {
                    throw new IllegalArgumentException("Give each included topic a different positive position.");
                }
            }
            paths.assign(teacherId, studentId, subjectId, ordered.values().stream().toList());
            redirect.addFlashAttribute("status", "Learning path assigned.");
        } catch (NumberFormatException exception) {
            redirect.addFlashAttribute("error", "Enter a whole number for each included topic.");
        } catch (IllegalArgumentException exception) {
            redirect.addFlashAttribute("error", exception.getMessage());
        }
        redirect.addAttribute("subjectId", subjectId);
        return "redirect:/teacher/students/" + studentId + "/learning-path";
    }

    private Long teacherId(Principal principal) {
        return teachers.findByEmail(principal.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Teacher account not found.")).getId();
    }
}
