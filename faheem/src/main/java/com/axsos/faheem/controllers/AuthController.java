package com.axsos.faheem.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.axsos.faheem.models.Teacher;
import com.axsos.faheem.services.TeacherService;

import jakarta.validation.Valid;

@Controller
public class AuthController {

	private final TeacherService teacherService;

	public AuthController(TeacherService teacherService) {
		this.teacherService = teacherService;
	}

	@GetMapping("/")
	public String home() {
		return "redirect:/login";
	}

	@GetMapping("/login")
	public String login() {
		// Spring Security handles POST /login itself.
		// We only need to show the page.
		return "login";
	}

	@GetMapping("/register")
	public String registerForm(@ModelAttribute("teacher") Teacher teacher) {
		return "register";
	}

	@PostMapping("/register")
	public String register(@Valid @ModelAttribute("teacher") Teacher teacher,
	                       BindingResult result,
	                       @RequestParam("confirmPassword") String confirmPassword,
	                       Model model) {

		// checks the annotations cannot do on their own
		if (teacher.getEmail() != null && teacherService.emailExists(teacher.getEmail())) {
			result.rejectValue("email", "", "That email is already registered");
		}
		if (teacher.getPassword() != null && teacher.getPassword().length() < 8) {
			result.rejectValue("password", "", "Password must be at least 8 characters");
		}
		if (!confirmPassword.equals(teacher.getPassword())) {
			result.rejectValue("password", "", "Passwords do not match");
		}

		if (result.hasErrors()) {
			copyErrorsToModel(result, model);
			return "register";
		}

		teacherService.register(teacher);
		return "redirect:/login?registered";
	}

	/**
	 * Copies each field error into the model as "<field>Error",
	 * so a plain JSP can print it without Spring's form tags.
	 */
	private void copyErrorsToModel(BindingResult result, Model model) {
		for (FieldError error : result.getFieldErrors()) {
			model.addAttribute(error.getField() + "Error", error.getDefaultMessage());
		}
	}
}
