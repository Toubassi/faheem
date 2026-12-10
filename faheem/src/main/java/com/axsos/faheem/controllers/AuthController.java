package com.axsos.faheem.controllers;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import jakarta.validation.Valid;

import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.axsos.faheem.config.SecurityConfig;
import com.axsos.faheem.forms.TeacherRegistrationForm;
import com.axsos.faheem.models.Teacher;
import com.axsos.faheem.repositories.TeacherRepository;

@Controller
public class AuthController {

	private final TeacherRepository teacherRepository;
	private final PasswordEncoder passwordEncoder;

	public AuthController(TeacherRepository teacherRepository, PasswordEncoder passwordEncoder) {
		this.teacherRepository = teacherRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@GetMapping("/")
	public String home(Authentication authentication) {
		return "redirect:" + SecurityConfig.homePath(authentication);
	}

	@GetMapping("/login")
	public String login(Authentication authentication, Model model) {
		String home = SecurityConfig.homePath(authentication);
		if (!"/login".equals(home)) return "redirect:" + home;
		model.addAttribute("currentPage", "login");
		model.addAttribute("form", new TeacherRegistrationForm());
		return "auth-book";
	}

	@GetMapping("/register")
	public String register(Authentication authentication, Model model) {
		String home = SecurityConfig.homePath(authentication);
		if (!"/login".equals(home)) return "redirect:" + home;
		model.addAttribute("form", new TeacherRegistrationForm());
		model.addAttribute("currentPage", "register");
		return "auth-book";
	}

	@PostMapping("/register")
	public String createTeacher(@Valid @ModelAttribute("form") TeacherRegistrationForm form,
			BindingResult bindingResult, Model model) {
		List<String> errors = new ArrayList<>();

		if (!Objects.equals(form.getPassword(), form.getConfirmPassword())) {
			errors.add("The passwords do not match.");
		}
		if (form.getEmail() != null
				&& teacherRepository.existsByEmail(form.getEmail().trim().toLowerCase(Locale.ROOT))) {
			errors.add("An account already exists for this email.");
		}
		bindingResult.getAllErrors().forEach(error -> errors.add(error.getDefaultMessage()));

		if (!errors.isEmpty()) {
			model.addAttribute("errors", errors);
			model.addAttribute("currentPage", "register");
			return "auth-book";
		}

		Teacher teacher = new Teacher();
		teacher.setFirstName(form.getFirstName().trim());
		teacher.setLastName(form.getLastName().trim());
		teacher.setEmail(form.getEmail().trim().toLowerCase(Locale.ROOT));
		teacher.setPassword(passwordEncoder.encode(form.getPassword()));
		teacherRepository.save(teacher);

		return "redirect:/login?registered";
	}
}
