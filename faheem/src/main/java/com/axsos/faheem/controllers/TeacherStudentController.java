package com.axsos.faheem.controllers;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.groups.Default;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.axsos.faheem.forms.StudentCreationForm;
import com.axsos.faheem.forms.StudentEditForm;
import com.axsos.faheem.services.TeacherService;
import com.axsos.faheem.services.TeacherStudentService;

/**
 * My Students. A teacher only ever sees and changes their own students;
 * TeacherStudentService answers 404 for anyone else's.
 */
@Controller
@RequestMapping("/teacher/students")
public class TeacherStudentController {

	private final TeacherService teacherService;
	private final TeacherStudentService teacherStudentService;

	public TeacherStudentController(TeacherService teacherService, TeacherStudentService teacherStudentService) {
		this.teacherService = teacherService;
		this.teacherStudentService = teacherStudentService;
	}

	@GetMapping({"", "/"})
	public String students(Principal principal, Model model) {
		model.addAttribute("form", new StudentCreationForm());
		model.addAttribute("myStudents", teacherStudentService.roster(teacherService.currentId(principal)));
		return "teacher-students";
	}

	@PostMapping
	public String createStudent(@Validated({Default.class, StudentCreationForm.OnCreate.class})
			@ModelAttribute("form") StudentCreationForm form, BindingResult bindingResult,
			Principal principal, Model model, RedirectAttributes redirect) {
		Long teacherId = teacherService.currentId(principal);
		List<String> errors = new ArrayList<>(teacherStudentService.problemsWith(form));
		bindingResult.getAllErrors().forEach(error -> errors.add(error.getDefaultMessage()));
		if (!errors.isEmpty()) {
			model.addAttribute("errors", errors);
			model.addAttribute("myStudents", teacherStudentService.roster(teacherId));
			return "teacher-students";
		}
		teacherStudentService.create(teacherId, form);
		redirect.addFlashAttribute("status", "Student account created.");
		return "redirect:/teacher/students";
	}

	@GetMapping("/{id}")
	public String details(@PathVariable Long id, @RequestParam(required = false) Integer schoolYear,
			Principal principal, Model model) {
		Long teacherId = teacherService.currentId(principal);
		model.addAllAttributes(teacherStudentService.details(teacherId, id, schoolYear));
		model.addAttribute("form", teacherStudentService.editForm(teacherStudentService.ownStudent(teacherId, id), teacherId));
		return "teacher-student-details";
	}

	@PostMapping("/{id}")
	public String update(@PathVariable Long id, @Valid @ModelAttribute("form") StudentEditForm form,
			BindingResult bindingResult, Principal principal, Model model, RedirectAttributes redirect) {
		Long teacherId = teacherService.currentId(principal);
		List<String> errors = new ArrayList<>(teacherStudentService.problemsWith(form, id));
		bindingResult.getAllErrors().forEach(error -> errors.add(error.getDefaultMessage()));
		if (errors.isEmpty()) {
			teacherStudentService.update(teacherId, id, form);
			redirect.addFlashAttribute("status", "Student account updated.");
			return "redirect:/teacher/students/" + id;
		}
		model.addAllAttributes(teacherStudentService.details(teacherId, id, null));
		model.addAttribute("errors", errors);
		model.addAttribute("openEdit", true);
		return "teacher-student-details";
	}

	@PostMapping("/{id}/delete")
	public String delete(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
		try {
			teacherStudentService.delete(teacherService.currentId(principal), id);
			redirect.addFlashAttribute("status", "Student account deleted.");
			return "redirect:/teacher/students";
		} catch (IllegalArgumentException problem) {
			redirect.addFlashAttribute("error", problem.getMessage());
			return "redirect:/teacher/students/" + id;
		}
	}

	@PostMapping("/{id}/roster/remove")
	public String removeFromRoster(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
		teacherStudentService.removeFromRoster(teacherService.currentId(principal), id);
		redirect.addFlashAttribute("status", "Student removed from your list.");
		return "redirect:/teacher/students";
	}
}
