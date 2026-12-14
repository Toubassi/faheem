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
		if (!"/login".equals(home)) return "redirect:" + home; //prevents already logged in users to go to the login page
		model.addAttribute("currentPage", "login");
		return "auth-book";
	}


	@GetMapping("/register")
	public String register(Authentication authentication, Model model) {
		String home = SecurityConfig.homePath(authentication);
		if (!"/login".equals(home)) return "redirect:" + home;
		model.addAttribute("currentPage", "register");
		return "auth-book";
	}
}
