package com.axsos.faheem.controllers;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.axsos.faheem.dto.SchoolAccount;
import com.axsos.faheem.models.SubscriptionPlan;
import com.axsos.faheem.services.AdminSchoolService;
import com.axsos.faheem.services.AdminTeacherService;

/**
 * Admin Schools pages (subscriptions, teachers, payments) and the
 * Revenue page. All rules live in AdminSchoolService.
 */
@Controller
public class AdminSchoolController {

	private final AdminSchoolService schoolService;
	private final AdminTeacherService teacherService;

	public AdminSchoolController(AdminSchoolService schoolService, AdminTeacherService teacherService) {
		this.schoolService = schoolService;
		this.teacherService = teacherService;
	}

	@GetMapping({"/admin/schools", "/admin/schools/"})
	public String schools(Model model) {
		model.addAttribute("adminSection", "schools");
		model.addAttribute("accounts", schoolService.accounts());
		model.addAttribute("plans", SubscriptionPlan.values());
		model.addAttribute("today", schoolService.today());
		return "admin-schools";
	}

	@PostMapping("/admin/schools")
	public String create(@RequestParam(defaultValue = "") String name, @RequestParam(defaultValue = "") String plan,
			@RequestParam(defaultValue = "") String price, @RequestParam(defaultValue = "") String startDate,
			RedirectAttributes redirect) {
		try {
			var school = schoolService.create(name, plan, price, startDate);
			redirect.addFlashAttribute("status", "School created.");
			return "redirect:/admin/schools/" + school.getId();
		} catch (IllegalArgumentException exception) {
			redirect.addFlashAttribute("error", exception.getMessage());
			redirect.addFlashAttribute("schoolName", name);
			redirect.addFlashAttribute("schoolPlan", plan);
			redirect.addFlashAttribute("schoolPrice", price);
			redirect.addFlashAttribute("schoolStart", startDate);
			return "redirect:/admin/schools";
		}
	}

	// one school: its subscription, teachers and payments
	@GetMapping("/admin/schools/{id}")
	public String school(@PathVariable Long id, Model model) {
		model.addAttribute("adminSection", "schools");
		model.addAttribute("school", schoolService.find(id));
		model.addAttribute("account", schoolService.account(id));
		model.addAttribute("plans", SubscriptionPlan.values());
		model.addAttribute("schoolTeachers", schoolService.teachersOf(id));
		model.addAttribute("otherTeachers", schoolService.teachersNotIn(id));
		model.addAttribute("payments", schoolService.paymentsOf(id));
		model.addAttribute("suggested", schoolService.suggestedPayment(id));
		return "admin-school";
	}

	@PostMapping("/admin/schools/{id}")
	public String edit(@PathVariable Long id, @RequestParam(defaultValue = "") String name,
			@RequestParam(defaultValue = "") String plan, @RequestParam(defaultValue = "") String price,
			@RequestParam(defaultValue = "") String startDate, RedirectAttributes redirect) {
		try {
			schoolService.edit(id, name, plan, price, startDate);
			redirect.addFlashAttribute("status", "School updated.");
		} catch (IllegalArgumentException exception) {
			redirect.addFlashAttribute("error", exception.getMessage());
		}
		return "redirect:/admin/schools/" + id;
	}

	@PostMapping("/admin/schools/{id}/delete")
	public String delete(@PathVariable Long id, RedirectAttributes redirect) {
		try {
			schoolService.delete(id);
			redirect.addFlashAttribute("status", "School deleted.");
			return "redirect:/admin/schools";
		} catch (IllegalArgumentException exception) {
			redirect.addFlashAttribute("error", exception.getMessage());
			return "redirect:/admin/schools/" + id;
		}
	}

	@PostMapping("/admin/schools/{id}/teachers")
	public String addTeacher(@PathVariable Long id, @RequestParam(required = false) Long teacherId,
			RedirectAttributes redirect) {
		if (teacherId == null) {
			redirect.addFlashAttribute("error", "Choose a teacher.");
		} else {
			teacherService.setSchool(teacherId, id);
			redirect.addFlashAttribute("status", "Teacher added to this school.");
		}
		return "redirect:/admin/schools/" + id + "#teachers";
	}

	@PostMapping("/admin/schools/{id}/teachers/{teacherId}/remove")
	public String removeTeacher(@PathVariable Long id, @PathVariable Long teacherId, RedirectAttributes redirect) {
		try {
			teacherService.removeFromSchool(teacherId, id);
			redirect.addFlashAttribute("status", "Teacher unassigned. They now have no school.");
		} catch (IllegalArgumentException exception) {
			redirect.addFlashAttribute("error", exception.getMessage());
		}
		return "redirect:/admin/schools/" + id + "#teachers";
	}

	@PostMapping("/admin/schools/{id}/payments")
	public String recordPayment(@PathVariable Long id, @RequestParam(defaultValue = "") String amount,
			@RequestParam(defaultValue = "") String paidDate, @RequestParam(defaultValue = "") String periodStart,
			@RequestParam(defaultValue = "") String periodEnd, RedirectAttributes redirect) {
		try {
			schoolService.recordPayment(id, amount, paidDate, periodStart, periodEnd);
			redirect.addFlashAttribute("status", "Payment recorded.");
		} catch (IllegalArgumentException exception) {
			redirect.addFlashAttribute("error", exception.getMessage());
		}
		return "redirect:/admin/schools/" + id + "#payments";
	}

	@GetMapping("/admin/revenue")
	public String revenue(Model model) {
		List<SchoolAccount> accounts = schoolService.accounts();
		model.addAttribute("adminSection", "revenue");
		model.addAttribute("totalRevenue", schoolService.totalRevenue());
		model.addAttribute("revenueThisMonth", schoolService.revenueThisMonth());
		model.addAttribute("revenueThisYear", schoolService.revenueThisYear());
		model.addAttribute("bySchool", schoolService.byRevenue(accounts));
		model.addAttribute("needingPayment", schoolService.needingPayment(accounts));
		model.addAttribute("recentPayments", schoolService.recentPayments());
		model.addAttribute("today", schoolService.today());
		return "admin-revenue";
	}
}
