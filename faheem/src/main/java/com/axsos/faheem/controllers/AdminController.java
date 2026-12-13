package com.axsos.faheem.controllers;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;

import com.axsos.faheem.dto.SchoolAccount;
import com.axsos.faheem.services.AdminSchoolService;
import com.axsos.faheem.services.AdminService;

/**
 * Admin Overview. /admin/** is locked to ROLE_ADMIN in SecurityConfig;
 * admins sign in on the normal /login page.
 */
@Controller
public class AdminController {

	private final AdminService adminService;
	private final AdminSchoolService schoolService;

	public AdminController(AdminService adminService, AdminSchoolService schoolService) {
		this.adminService = adminService;
		this.schoolService = schoolService;
	}

	@GetMapping({"/admin", "/admin/"})
	public String overview(Authentication authentication, Model model) {
		model.addAttribute("adminSection", "overview");
		model.addAttribute("adminName", authentication.getName());
		model.addAttribute("teacherCount", adminService.teacherCount());
		model.addAttribute("studentCount", adminService.studentCount());
		model.addAttribute("recentResults", adminService.recentResults());
		model.addAttribute("newestStudents", adminService.newestStudents());
		model.addAttribute("newestTeachers", adminService.newestTeachers());
		List<SchoolAccount> accounts = schoolService.accounts();
		model.addAttribute("schoolCount", accounts.size());
		model.addAttribute("totalRevenue", schoolService.totalRevenue());
		model.addAttribute("revenueThisMonth", schoolService.revenueThisMonth());
		model.addAttribute("needingPayment", schoolService.needingPayment(accounts));
		return "admin-overview";
	}
}
