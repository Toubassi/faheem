package com.axsos.faheem.controllers;

import java.security.Principal;
import java.util.List;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.axsos.faheem.models.Difficulty;
import com.axsos.faheem.repositories.CurriculumFileRepository;
import com.axsos.faheem.repositories.SubjectRepository;
import com.axsos.faheem.repositories.TeacherRepository;
import com.axsos.faheem.repositories.TopicRepository;
import com.axsos.faheem.services.CurriculumService;

@Controller
@RequestMapping("/teacher/subjects")
public class TeacherCurriculumController {
    private final CurriculumService curriculum;
    private final TeacherRepository teachers;
    private final SubjectRepository subjects;
    private final TopicRepository topics;
    private final CurriculumFileRepository files;

    public TeacherCurriculumController(CurriculumService curriculum, TeacherRepository teachers,
            SubjectRepository subjects, TopicRepository topics, CurriculumFileRepository files) {
        this.curriculum = curriculum;
        this.teachers = teachers;
        this.subjects = subjects;
        this.topics = topics;
        this.files = files;
    }

    @GetMapping
    public String subjects(Principal principal, Model model) {
        model.addAttribute("subjects", subjects.findByTeacherIdOrderByNameAsc(teacherId(principal)));
        model.addAttribute("catalog", CurriculumService.TOPIC_CATALOG);
        return "teacher-subjects";
    }

    @PostMapping
    public String create(Principal principal, @RequestParam String name, @RequestParam(defaultValue = "") String description,
            @RequestParam(required = false) Set<String> selected, @RequestParam List<MultipartFile> curriculumFiles,
            RedirectAttributes redirect) {
        try {
            var subject = curriculum.create(teacherId(principal), name, description, choices(selected), curriculumFiles);
            redirect.addFlashAttribute("status", "Subject created.");
            return "redirect:/teacher/subjects/" + subject.getId();
        } catch (IllegalArgumentException exception) {
            redirect.addFlashAttribute("error", exception.getMessage());
            redirect.addFlashAttribute("subjectName", name);
            redirect.addFlashAttribute("description", description);
            redirect.addFlashAttribute("selected", choices(selected));
            return "redirect:/teacher/subjects";
        }
    }

    @GetMapping("/{id}")
    public String subject(@PathVariable Long id, Principal principal, Model model) {
        model.addAttribute("subject", curriculum.ownedSubject(teacherId(principal), id));
        model.addAttribute("topics", topics.findBySubjectIdOrderByIdAsc(id));
        model.addAttribute("catalog", CurriculumService.TOPIC_CATALOG);
        model.addAttribute("fileCount", files.countBySubjectId(id));
        return "teacher-subject";
    }

    @PostMapping("/{id}/topics")
    public String addTopics(@PathVariable Long id, Principal principal, @RequestParam(required = false) Set<String> selected,
            @RequestParam(defaultValue = "") String topicName, @RequestParam(defaultValue = "") String description,
            @RequestParam(defaultValue = "BEGINNER") Difficulty difficulty, RedirectAttributes redirect) {
        try {
            curriculum.addTopics(teacherId(principal), id, choices(selected), topicName, description, difficulty);
            redirect.addFlashAttribute("status", "Topics saved.");
        } catch (IllegalArgumentException exception) {
            redirect.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/teacher/subjects/" + id;
    }

    @PostMapping("/{id}/curriculum")
    public String upload(@PathVariable Long id, Principal principal, @RequestParam List<MultipartFile> curriculumFiles,
            RedirectAttributes redirect) {
        try {
            curriculum.upload(teacherId(principal), id, curriculumFiles);
            redirect.addFlashAttribute("status", "Curriculum uploaded.");
        } catch (IllegalArgumentException exception) {
            redirect.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/teacher/subjects/" + id;
    }

    private Long teacherId(Principal principal) {
        return teachers.findByEmail(principal.getName()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Teacher not found.")).getId();
    }

    private Set<String> choices(Set<String> selected) {
        return selected == null ? Set.of() : selected;
    }

    @ExceptionHandler(org.springframework.web.multipart.MaxUploadSizeExceededException.class)
    public String uploadTooLarge(RedirectAttributes redirect) {
        redirect.addFlashAttribute("error", "Curriculum files must total at most 20 MB.");
        return "redirect:/teacher/subjects";
    }
}
