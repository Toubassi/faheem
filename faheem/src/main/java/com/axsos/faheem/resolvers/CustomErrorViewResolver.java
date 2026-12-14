package com.axsos.faheem.resolvers;

import java.util.Map;

import org.springframework.boot.webmvc.autoconfigure.error.ErrorViewResolver;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.ModelAndView;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Shows our own page instead of Spring's "Whitelabel Error Page".
 *
 * Spring Boot calls this whenever a request ends in an error status. It
 * used to answer only 404 and return null for everything else, which left
 * the raw Whitelabel page showing for 403 - easy to hit, since any student
 * who opens a /teacher/** URL gets one.
 *
 * It now answers every error with the same page, and passes the wording
 * for that particular status in the model.
 */
@Component
public class CustomErrorViewResolver implements ErrorViewResolver {

	@Override
	public ModelAndView resolveErrorView(HttpServletRequest request,
			HttpStatus status,
			Map<String, Object> model) {

		ModelAndView view = new ModelAndView("error-page");

		view.addObject("statusCode", status.value());

		if (status == HttpStatus.NOT_FOUND) {
			view.addObject("heading", "Page not found");
			view.addObject("message", "That address does not exist. It may have been "
					+ "mistyped, or the page may have moved.");

		} else if (status == HttpStatus.FORBIDDEN) {
			view.addObject("heading", "Not your page");
			view.addObject("message", "You are signed in, but this page belongs to a "
					+ "different kind of account.");

		} else if (status == HttpStatus.UNAUTHORIZED) {
			view.addObject("heading", "Please sign in again");
			view.addObject("message", "Your session has ended. Sign in and we will "
					+ "take you back.");

		} else if (status.is5xxServerError()) {
			view.addObject("heading", "Something went wrong");
			view.addObject("message", "The problem is on our side, not yours. Try "
					+ "again in a moment.");
			view.addObject("reference", model.get("reference"));

		} else {
			view.addObject("heading", "Something went wrong");
			view.addObject("message", "We could not complete that request.");
		}

		// where the button should take THIS person
		view.addObject("homeUrl", homeUrlForCurrentUser());
		view.addObject("homeLabel", homeLabelForCurrentUser());

		return view;
	}

	/*
	 * OUTSIDE THE BASICS: SecurityContextHolder.
	 *
	 * A controller normally receives Principal as a method argument, but
	 * this class is not a controller - Spring Boot calls it directly, with
	 * no Principal to hand. SecurityContextHolder is how you ask "who is
	 * signed in right now?" from anywhere in the application.
	 *
	 * This matters because the old page's button was a plain href="/", and
	 * "/" redirects to the login page. A signed-in student who mistyped a
	 * URL would click "Go back home" and land on the sign-in screen.
	 *
	 * Note: a visitor who is NOT signed in still has an Authentication - an
	 * anonymous one, holding ROLE_ANONYMOUS. That is why we look for the
	 * two real roles rather than trusting isAuthenticated().
	 */
	private String homeUrlForCurrentUser() {
		for (GrantedAuthority authority : currentAuthorities()) {
			if (authority.getAuthority().equals("ROLE_TEACHER")) {
				return "/teacher/dashboard";
			}
			if (authority.getAuthority().equals("ROLE_STUDENT")) {
				return "/student/dashboard";
			}
		}
		return "/login";
	}

	private String homeLabelForCurrentUser() {
		return homeUrlForCurrentUser().equals("/login")
				? "Go to sign in"
				: "Back to my dashboard";
	}

	private Iterable<? extends GrantedAuthority> currentAuthorities() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		return authentication == null ? java.util.List.of() : authentication.getAuthorities();
	}
}
