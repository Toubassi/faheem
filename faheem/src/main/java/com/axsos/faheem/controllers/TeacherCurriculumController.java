package com.axsos.faheem.controllers;

import java.security.Principal;
import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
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
        Long teacher = teacherId(principal);
        model.addAttribute("subjects", subjects.findByTeacherIdOrderByNameAsc(teacher));
        model.addAttribute("availableSubjects", subjects.findAvailableForTeacher(teacher));
        return "teacher-subjects";
    }

    @PostMapping
    public String create(Principal principal, @RequestParam String name, @RequestParam(defaultValue = "") String description,
            @RequestParam(required = false) List<MultipartFile> curriculumFiles,
            RedirectAttributes redirect) {
        try {
            var subject = curriculum.create(teacherId(principal), name, description,
                    curriculumFiles == null ? List.of() : curriculumFiles);
            redirect.addFlashAttribute("status", "Subject created. Add your first topic below.");
            return "redirect:/teacher/subjects/" + subject.getId() + "#subject-topics";
        } catch (IllegalArgumentException exception) {
            redirect.addFlashAttribute("error", exception.getMessage());
            redirect.addFlashAttribute("subjectName", name);
            redirect.addFlashAttribute("description", description);
            return "redirect:/teacher/subjects";
        }
    }

    @GetMapping("/{id}")
    public String subject(@PathVariable Long id, Principal principal, Model model) {
        model.addAttribute("subject", curriculum.ownedSubject(teacherId(principal), id));
        model.addAttribute("topics", topics.findBySubjectIdOrderByIdAsc(id));
        model.addAttribute("fileCount", files.countBySubjectId(id));
        return "teacher-subject";
    }

    @PostMapping("/{id}/topics")
    public String addTopic(@PathVariable Long id, Principal principal,
            @RequestParam(defaultValue = "") String topicName, @RequestParam(defaultValue = "") String description,
            @RequestParam(defaultValue = "BEGINNER") Difficulty difficulty, RedirectAttributes redirect) {
        try {
            curriculum.addTopic(teacherId(principal), id, topicName, description, difficulty);
            redirect.addFlashAttribute("status", "Topic added.");
        } catch (IllegalArgumentException exception) {
            redirect.addFlashAttribute("error", exception.getMessage());
            redirect.addFlashAttribute("topicName", topicName);
            redirect.addFlashAttribute("topicDescription", description);
            redirect.addFlashAttribute("topicDifficulty", difficulty.name());
        }
        return "redirect:/teacher/subjects/" + id + "#subject-topics";
    }

    @PostMapping("/reuse")
    public String reuse(Principal principal, @RequestParam Long sourceId, RedirectAttributes redirect) {
        try {
            var subject = curriculum.reuse(teacherId(principal), sourceId);
            redirect.addFlashAttribute("status", "Subject added to your subjects.");
            return "redirect:/teacher/subjects/" + subject.getId() + "#subject-topics";
        } catch (IllegalArgumentException exception) {
            redirect.addFlashAttribute("error", exception.getMessage());
            return "redirect:/teacher/subjects";
        }
    }

    @PostMapping("/{id}/topics/{topicId}/edit")
    public String editTopic(@PathVariable Long id, @PathVariable Long topicId, Principal principal,
            @RequestParam String topicName, @RequestParam(defaultValue = "") String description,
            @RequestParam Difficulty difficulty, RedirectAttributes redirect) {
        try {
            curriculum.editTopic(teacherId(principal), id, topicId, topicName, description, difficulty);
            redirect.addFlashAttribute("status", "Topic updated.");
        } catch (IllegalArgumentException exception) {
            redirect.addFlashAttribute("error", exception.getMessage());
            redirect.addFlashAttribute("editingTopicId", topicId);
            redirect.addFlashAttribute("editTopicName", topicName);
            redirect.addFlashAttribute("editTopicDescription", description);
            redirect.addFlashAttribute("editTopicDifficulty", difficulty);
        }
        return "redirect:/teacher/subjects/" + id + "#subject-topics";
    }

    @PostMapping("/{id}/topics/{topicId}/delete")
    public String deleteTopic(@PathVariable Long id, @PathVariable Long topicId, Principal principal,
            RedirectAttributes redirect) {
        try {
            curriculum.deleteTopic(teacherId(principal), id, topicId);
            redirect.addFlashAttribute("status", "Topic deleted.");
        } catch (IllegalArgumentException exception) {
            redirect.addFlashAttribute("error", exception.getMessage());
        } catch (DataIntegrityViolationException exception) {
            redirect.addFlashAttribute("error", "This topic is linked to student work and cannot be deleted.");
        }
        return "redirect:/teacher/subjects/" + id + "#subject-topics";
    }

    @PostMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Principal principal, @RequestParam String name,
            @RequestParam(defaultValue = "") String description, RedirectAttributes redirect) {
        try {
            curriculum.edit(teacherId(principal), id, name, description);
            redirect.addFlashAttribute("status", "Subject updated.");
        } catch (IllegalArgumentException exception) {
            redirect.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/teacher/subjects/" + id;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
        try {
            curriculum.delete(teacherId(principal), id);
            redirect.addFlashAttribute("status", "Subject deleted.");
            return "redirect:/teacher/subjects";
        } catch (IllegalArgumentException exception) {
            redirect.addFlashAttribute("error", exception.getMessage());
        } catch (DataIntegrityViolationException exception) {
            redirect.addFlashAttribute("error", "This subject is still linked to student work and cannot be deleted.");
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

    @ExceptionHandler(org.springframework.web.multipart.MaxUploadSizeExceededException.class)
    public String uploadTooLarge(RedirectAttributes redirect) {
        redirect.addFlashAttribute("error", "Curriculum files must total at most 20 MB.");
        return "redirect:/teacher/subjects";
    }
}
