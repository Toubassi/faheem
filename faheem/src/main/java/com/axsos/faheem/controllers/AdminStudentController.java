package com.axsos.faheem.controllers;

import java.util.ArrayList;
import java.util.List;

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
import com.axsos.faheem.models.Student;
import com.axsos.faheem.models.Teacher;
import com.axsos.faheem.services.AdminService;
import com.axsos.faheem.services.AdminStudentService;

/**
 * Admin Students: list, create, edit, choose teachers, delete.
 */
@Controller
@RequestMapping("/admin/students")
public class AdminStudentController {

	private final AdminService adminService;
	private final AdminStudentService studentService;

	public AdminStudentController(AdminService adminService, AdminStudentService studentService) {
		this.adminService = adminService;
		this.studentService = studentService;
	}

	@GetMapping({"", "/"})
	public String students(Model model) {
		model.addAttribute("form", new StudentCreationForm());
		return showList(model, List.of(), List.of());
	}

	@PostMapping
	public String create(@Validated({Default.class, StudentCreationForm.OnCreate.class})
			@ModelAttribute("form") StudentCreationForm form, BindingResult bindingResult,
			@RequestParam(required = false) List<Long> teacherIds, Model model, RedirectAttributes redirect) {
		List<String> errors = new ArrayList<>(studentService.problemsWith(form, null));
		bindingResult.getAllErrors().forEach(error -> errors.add(error.getDefaultMessage()));
		if (errors.isEmpty()) {
			try {
				Student student = studentService.create(form, teacherIds);
				redirect.addFlashAttribute("status", "Student account created for " + student.getUsername() + ".");
				return "redirect:/admin/students";
			} catch (IllegalArgumentException exception) {
				errors.add(exception.getMessage());
			}
		}
		return showList(model, errors, teacherIds == null ? List.of() : teacherIds);
	}

	@GetMapping("/{id}")
	public String details(@PathVariable Long id, Model model) {
		Student student = studentService.find(id);
		StudentEditForm form = new StudentEditForm();
		form.setFirstName(student.getFirstName());
		form.setLastName(student.getLastName());
		form.setUsername(student.getUsername());
		model.addAttribute("form", form);
		return showDetails(student, model, List.of());
	}

	@PostMapping("/{id}")
	public String update(@PathVariable Long id, @Validated @ModelAttribute("form") StudentEditForm form,
			BindingResult bindingResult, Model model, RedirectAttributes redirect) {
		List<String> errors = new ArrayList<>(studentService.problemsWith(form, id));
		bindingResult.getAllErrors().forEach(error -> errors.add(error.getDefaultMessage()));
		if (!errors.isEmpty()) {
			return showDetails(studentService.find(id), model, errors);
		}
		studentService.update(id, form);
		redirect.addFlashAttribute("status", "Student account updated.");
		return "redirect:/admin/students/" + id;
	}

	// assign, move or unassign teachers: the ticked boxes become the student's teachers
	@PostMapping("/{id}/teachers")
	public String setTeachers(@PathVariable Long id, @RequestParam(required = false) List<Long> teacherIds,
			RedirectAttributes redirect) {
		try {
			studentService.setTeachers(id, teacherIds);
			redirect.addFlashAttribute("status", "Teachers saved.");
		} catch (IllegalArgumentException exception) {
			redirect.addFlashAttribute("error", exception.getMessage());
		}
		return "redirect:/admin/students/" + id + "#teachers";
	}

	@GetMapping("/{id}/delete")
	public String confirmDelete(@PathVariable Long id, Model model) {
		model.addAttribute("adminSection", "students");
		model.addAttribute("student", studentService.find(id));
		return "admin-student-delete";
	}

	@PostMapping("/{id}/delete")
	public String delete(@PathVariable Long id, RedirectAttributes redirect) {
		studentService.delete(id);
		redirect.addFlashAttribute("status", "Student account deleted.");
		return "redirect:/admin/students";
	}

	private String showList(Model model, List<String> errors, List<Long> chosenTeacherIds) {
		model.addAttribute("adminSection", "students");
		model.addAttribute("students", adminService.allStudents());
		model.addAttribute("allTeachers", adminService.allTeachers());
		model.addAttribute("chosenTeacherIds", chosenTeacherIds);
		model.addAttribute("errors", errors);
		return "admin-students";
	}

	private String showDetails(Student student, Model model, List<String> errors) {
		model.addAttribute("adminSection", "students");
		model.addAttribute("student", student);
		model.addAttribute("allTeachers", adminService.allTeachers());
		List<Long> linked = new ArrayList<>();
		for (Teacher teacher : student.getTeachers()) linked.add(teacher.getId());
		model.addAttribute("linkedTeacherIds", linked);
		model.addAttribute("errors", errors);
		return "admin-student";
	}
}
