package com.axsos.faheem.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.axsos.faheem.models.Student;
import com.axsos.faheem.models.Theme;
import com.axsos.faheem.repositories.StudentRepository;
import com.axsos.faheem.services.StudentPrincipal;

/**
 * Where a student picks their theme.
 *
 * Every theme is available to everyone - no levels, no unlocks.
 */
@Controller
public class StudentThemeController {

	private final StudentRepository students;

	public StudentThemeController(StudentRepository students) {
		this.students = students;
	}

	@GetMapping("/student/themes")
	public String themes(Authentication authentication, Model model) {
		Student student = currentStudent(authentication);
		model.addAttribute("themes", List.of(Theme.values()));
		model.addAttribute("chosen", student.getTheme());
		return "student-themes";
	}

	/*
	 * @Transactional, so Hibernate writes the change when the method ends.
	 * There is no save() call for the same reason as elsewhere: inside a
	 * transaction, changing a loaded entity is enough.
	 */
	@PostMapping("/student/themes")
	@Transactional
	public String choose(@RequestParam("theme") String themeId,
	                     Authentication authentication,
	                     RedirectAttributes redirect) {

		Student student = currentStudent(authentication);

		/*
		 * fromId falls back to AUTO for anything unrecognised, so a posted
		 * value that is not a real theme can never be written to the row.
		 */
		Theme theme = Theme.fromId(themeId);
		student.setTheme(theme.getId());
		redirect.addFlashAttribute("status", theme.getLabel() + " applied.");
		return "redirect:/student/themes";
	}

	private Student currentStudent(Authentication authentication) {
		return students.findById(StudentPrincipal.idOf(authentication))
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND, "Student account not found."));
	}
}
