package com.axsos.faheem.controllers;

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.axsos.faheem.forms.TeacherRegistrationForm;
import com.axsos.faheem.models.Teacher;
import com.axsos.faheem.services.AdminTeacherService;

/**
 * Admin Teachers page: list, add, disable / enable, delete.
 */
@Controller
@RequestMapping("/admin/teachers")
public class AdminTeacherController {

	private final AdminTeacherService teacherService;

	public AdminTeacherController(AdminTeacherService teacherService) {
		this.teacherService = teacherService;
	}

	@GetMapping({"", "/"})
	public String teachers(Model model) {
		model.addAttribute("form", new TeacherRegistrationForm());
		return showTeachers(model, List.of());
	}

	@PostMapping
	public String create(@Valid @ModelAttribute("form") TeacherRegistrationForm form, BindingResult bindingResult,
			@RequestParam(required = false) Long schoolId, Model model, RedirectAttributes redirect) {
		List<String> errors = new ArrayList<>(teacherService.problemsWith(form));
		bindingResult.getAllErrors().forEach(error -> errors.add(error.getDefaultMessage()));
		if (!errors.isEmpty()) {
			model.addAttribute("chosenSchoolId", schoolId);
			return showTeachers(model, errors);
		}
		Teacher teacher;
		try {
			teacher = teacherService.create(form, schoolId);
		} catch (IllegalArgumentException exception) {
			return showTeachers(model, List.of(exception.getMessage()));
		}
		redirect.addFlashAttribute("status", "Teacher account created for " + teacher.getEmail() + ".");
		return "redirect:/admin/teachers";
	}

	// assign, move or unassign (empty schoolId = no school)
	@PostMapping("/{id}/school")
	public String setSchool(@PathVariable Long id, @RequestParam(required = false) Long schoolId,
			RedirectAttributes redirect) {
		try {
			teacherService.setSchool(id, schoolId);
			redirect.addFlashAttribute("status", schoolId == null ? "Teacher removed from their school." : "Teacher's school saved.");
		} catch (IllegalArgumentException exception) {
			redirect.addFlashAttribute("error", exception.getMessage());
		}
		return "redirect:/admin/teachers";
	}

	@PostMapping("/{id}/disable")
	public String disable(@PathVariable Long id, RedirectAttributes redirect) {
		teacherService.setDisabled(id, true);
		redirect.addFlashAttribute("status", "Teacher disabled. They can no longer sign in.");
		return "redirect:/admin/teachers";
	}

	@PostMapping("/{id}/enable")
	public String enable(@PathVariable Long id, RedirectAttributes redirect) {
		teacherService.setDisabled(id, false);
		redirect.addFlashAttribute("status", "Teacher enabled. They can sign in again.");
		return "redirect:/admin/teachers";
	}

	@GetMapping("/{id}/delete")
	public String confirmDelete(@PathVariable Long id, Model model) {
		model.addAttribute("adminSection", "teachers");
		model.addAttribute("teacher", teacherService.find(id));
		model.addAttribute("subjectCount", teacherService.subjectCount(id));
		return "admin-teacher-delete";
	}

	@PostMapping("/{id}/delete")
	public String delete(@PathVariable Long id, RedirectAttributes redirect) {
		try {
			teacherService.delete(id);
			redirect.addFlashAttribute("status", "Teacher account deleted.");
		} catch (IllegalArgumentException exception) {
			redirect.addFlashAttribute("error", exception.getMessage());
		}
		return "redirect:/admin/teachers";
	}

	private String showTeachers(Model model, List<String> errors) {
		model.addAttribute("adminSection", "teachers");
		model.addAttribute("teachers", teacherService.allTeachers());
		model.addAttribute("schools", teacherService.schoolChoices());
		model.addAttribute("errors", errors);
		return "admin-teachers";
	}
}
