package com.axsos.faheem.controllers;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.axsos.faheem.config.SecurityConfig;

@Controller
public class AuthController {

	@GetMapping("/")
	public String home(Authentication authentication) {
		return "redirect:" + SecurityConfig.homePath(authentication);
	}

	@GetMapping("/login")
	public String login(Authentication authentication, Model model) {
		String home = SecurityConfig.homePath(authentication);
		if (!"/login".equals(home)) return "redirect:" + home;
		model.addAttribute("currentPage", "login");
		return "auth-book";
	}

	/*
	 * Teacher self-registration is CLOSED. Teacher accounts are created by
	 * the admin (/admin/teachers). This page only tells a teacher who to
	 * ask; the old POST /register handler was removed, so nothing can be
	 * created from here.
	 */
	@GetMapping("/register")
	public String register(Authentication authentication, Model model) {
		String home = SecurityConfig.homePath(authentication);
		if (!"/login".equals(home)) return "redirect:" + home;
		model.addAttribute("currentPage", "register");
		return "auth-book";
	}
}
