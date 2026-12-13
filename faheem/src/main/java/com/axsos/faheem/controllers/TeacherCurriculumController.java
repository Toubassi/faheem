package com.axsos.faheem.controllers;

import java.security.Principal;
import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.axsos.faheem.services.CurriculumService;
import com.axsos.faheem.services.TeacherService;

/**
 * My Subjects: the teacher creates, edits and deletes their own subjects
 * and uploads the curriculum Gemini reads.
 */
@Controller
@RequestMapping("/teacher/subjects")
public class TeacherCurriculumController {

    private final CurriculumService curriculumService;
    private final TeacherService teacherService;

    public TeacherCurriculumController(CurriculumService curriculumService, TeacherService teacherService) {
        this.curriculumService = curriculumService;
        this.teacherService = teacherService;
    }

    @GetMapping
    public String subjects(Principal principal, Model model) {
        model.addAttribute("subjects", curriculumService.subjectsOf(teacherService.currentId(principal)));
        return "teacher-subjects";
    }

    @PostMapping
    public String create(Principal principal, @RequestParam String name, @RequestParam(defaultValue = "") String description,
            @RequestParam List<MultipartFile> curriculumFiles, RedirectAttributes redirect) {
        try {
            var subject = curriculumService.create(teacherService.currentId(principal), name, description, curriculumFiles);
            redirect.addFlashAttribute("status", "Subject created.");
            return "redirect:/teacher/subjects/" + subject.getId();
        } catch (IllegalArgumentException problem) {
            redirect.addFlashAttribute("error", problem.getMessage());
            return "redirect:/teacher/subjects";
        }
    }

    @GetMapping("/{id}")
    public String subject(@PathVariable Long id, Principal principal, Model model) {
        model.addAttribute("subject", curriculumService.ownedSubject(teacherService.currentId(principal), id));
        model.addAttribute("fileCount", curriculumService.fileCount(id));
        return "teacher-subject";
    }

    @PostMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Principal principal, @RequestParam String name,
            @RequestParam(defaultValue = "") String description, RedirectAttributes redirect) {
        try {
            curriculumService.edit(teacherService.currentId(principal), id, name, description);
            redirect.addFlashAttribute("status", "Subject updated.");
        } catch (IllegalArgumentException problem) {
            redirect.addFlashAttribute("error", problem.getMessage());
        }
        return "redirect:/teacher/subjects/" + id;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
        try {
            curriculumService.delete(teacherService.currentId(principal), id);
            redirect.addFlashAttribute("status", "Subject deleted.");
            return "redirect:/teacher/subjects";
        } catch (IllegalArgumentException problem) {
            redirect.addFlashAttribute("error", problem.getMessage());
        } catch (DataIntegrityViolationException stillLinked) {
            redirect.addFlashAttribute("error", "This subject is still linked to student work and cannot be deleted.");
        }
        return "redirect:/teacher/subjects/" + id;
    }

    @PostMapping("/{id}/curriculum")
    public String upload(@PathVariable Long id, Principal principal, @RequestParam List<MultipartFile> curriculumFiles,
            RedirectAttributes redirect) {
        try {
            curriculumService.upload(teacherService.currentId(principal), id, curriculumFiles);
            redirect.addFlashAttribute("status", "Curriculum uploaded.");
        } catch (IllegalArgumentException problem) {
            redirect.addFlashAttribute("error", problem.getMessage());
        }
        return "redirect:/teacher/subjects/" + id;
    }

    // OUTSIDE THE BASICS: @ExceptionHandler catches the too-big upload before it reaches a method.
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String uploadTooLarge(RedirectAttributes redirect) {
        redirect.addFlashAttribute("error", "Curriculum files must total at most 20 MB.");
        return "redirect:/teacher/subjects";
    }
}
