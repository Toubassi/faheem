package com.axsos.faheem.config;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.SessionAttribute;

import com.axsos.faheem.models.Theme;
import com.axsos.faheem.repositories.StudentRepository;
import com.axsos.faheem.repositories.TeacherRepository;

/**
 * Puts the current theme id into the model of EVERY page.
 *
 * OUTSIDE THE BASICS: @ControllerAdvice.
 *
 * A normal @Controller serves its own URLs. A @ControllerAdvice applies to
 * all of them at once, and a @ModelAttribute method inside it runs before
 * every handler, adding its return value to that page's model. So each JSP
 * can write <html data-theme="${currentTheme}"> without a single controller
 * having to remember to set it.
 *
 * The alternative was editing every controller and never forgetting one.
 */
@ControllerAdvice
public class ThemeAdvice {
	public static final String ADMIN_THEME = "adminTheme";

	private final StudentRepository studentRepo;
	private final TeacherRepository teacherRepo;

	public ThemeAdvice(StudentRepository studentRepo, TeacherRepository teacherRepo) {
		this.studentRepo = studentRepo;
		this.teacherRepo = teacherRepo;
	}

	// The name in the teacher / admin sidebar. Students get theirs from
	// StudentNavigationConfig. Teachers show their full name; an admin
	// shows the name they signed in with.
	@ModelAttribute("navStaffName")
	public String navStaffName(Authentication authentication) {
		if (authentication == null || authentication.getPrincipal() instanceof StudentPrincipal) return "";
		return teacherRepo.findByEmail(authentication.getName())
				.map(teacher -> (teacher.getFirstName() + " " + teacher.getLastName()).strip())
				.orElse(authentication.getName());
	}

	@ModelAttribute("currentTheme")
	public String currentTheme(Authentication authentication,
			@SessionAttribute(name = ADMIN_THEME, required = false) Theme adminTheme) {
		// nobody signed in - the login page follows the device
		if (authentication == null) {
			return Theme.AUTO.getId();
		}
		if (authentication.getAuthorities().stream().anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()))) {
			return adminTheme == null ? Theme.AUTO.getId() : adminTheme.getId();
		}

		/*
		 * A student's principal is our own StudentPrincipal, which carries
		 * the id. A teacher signs in with an email, so their principal is
		 * Spring's plain User and we look the row up by name.
		 */
		if (!(authentication.getPrincipal() instanceof StudentPrincipal)) {
			return teacherRepo.findByEmail(authentication.getName())
					.map(teacher -> Theme.fromId(teacher.getTheme()).getId())
					.orElse(Theme.AUTO.getId());
		}
		/*
		 * Run the stored id through Theme.fromId rather than using it raw.
		 * A row can hold a theme that no longer exists - one that was
		 * renamed or retired - and writing that straight into the page
		 * would leave data-theme pointing at nothing. fromId falls back
		 * to AUTO, so the page always gets a theme that is really there.
		 */
		return studentRepo.findById(StudentPrincipal.idOf(authentication))
				.map(student -> Theme.fromId(student.getTheme()).getId())
				.orElse(Theme.AUTO.getId());
	}
}
