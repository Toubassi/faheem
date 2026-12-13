package com.axsos.faheem.controllers;

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.axsos.faheem.forms.AdminForm;
import com.axsos.faheem.models.Admin;
import com.axsos.faheem.services.AdminService;

/**
 * Admin Admins page: every admin, and a form any admin can use to add one.
 */
@Controller
@RequestMapping("/admin/admins")
public class AdminAccountController {

	private final AdminService adminService;

	public AdminAccountController(AdminService adminService) {
		this.adminService = adminService;
	}

	@GetMapping({"", "/"})
	public String admins(Model model) {
		model.addAttribute("form", new AdminForm());
		return showAdmins(model, List.of());
	}

	@PostMapping
	public String create(@Valid @ModelAttribute("form") AdminForm form, BindingResult bindingResult,
			Model model, RedirectAttributes redirect) {
		List<String> errors = new ArrayList<>(adminService.problemsWith(form));
		bindingResult.getAllErrors().forEach(error -> errors.add(error.getDefaultMessage()));
		if (!errors.isEmpty()) {
			return showAdmins(model, errors);
		}
		Admin admin = adminService.createAdmin(form);
		redirect.addFlashAttribute("status", "Admin account created for " + admin.getEmail()
				+ ". They sign in on the normal sign-in page.");
		return "redirect:/admin/admins";
	}

	private String showAdmins(Model model, List<String> errors) {
		model.addAttribute("adminSection", "admins");
		model.addAttribute("admins", adminService.allAdmins());
		model.addAttribute("errors", errors);
		return "admin-admins";
	}
}
