package com.axsos.faheem.controllers;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.axsos.faheem.models.ShopItem;
import com.axsos.faheem.models.Tutor;
import com.axsos.faheem.services.StudentPrincipal;
import com.axsos.faheem.services.StudentRewardsService;

// The gold shop: fun classroom items from the teacher and AI tutor skins.
@Controller
public class StudentShopController {
	private final StudentRewardsService rewards;

	public StudentShopController(StudentRewardsService rewards) {
		this.rewards = rewards;
	}

	@GetMapping("/student/shop")
	public String shop(Authentication authentication, Model model) {
		Long studentId = StudentPrincipal.idOf(authentication);
		model.addAttribute("items", List.of(ShopItem.values()));
		model.addAttribute("owned", rewards.ownedSkins(studentId));
		model.addAttribute("unlockedTutors", rewards.tutorLook(studentId).unlocked());
		model.addAttribute("purchases", rewards.purchases(studentId));
		return "student-shop";
	}

	@PostMapping("/student/shop")
	public String buy(@RequestParam String item, Authentication authentication, RedirectAttributes redirect) {
		ShopItem chosen = ShopItem.fromCode(item);
		if (chosen == null) {
			redirect.addFlashAttribute("error", "That item is not in the shop.");
			return "redirect:/student/shop";
		}
		String problem = rewards.buy(StudentPrincipal.idOf(authentication), chosen);
		if (problem != null) {
			redirect.addFlashAttribute("error", problem);
		} else {
			redirect.addFlashAttribute("status", chosen.isSkin()
					? "You got the " + chosen.getTitle() + "! Your AI tutor is wearing it now."
					: "You bought: " + chosen.getTitle() + ". Your teacher will see your request.");
			redirect.addFlashAttribute("goldPop", -chosen.getCost());
		}
		return "redirect:/student/shop";
	}

	// Choose which bought skin the AI tutor wears ("" for the everyday look).
	// subjectId and topicId keep the open chat on the page after the change.
	@PostMapping("/student/tutor/skin")
	public String wear(@RequestParam(defaultValue = "") String skin, @RequestParam(required = false) Long subjectId,
			@RequestParam(required = false) Long topicId, Authentication authentication, RedirectAttributes redirect) {
		ShopItem chosen = ShopItem.fromCode(skin);
		rewards.wearSkin(StudentPrincipal.idOf(authentication), chosen != null && chosen.isSkin() ? chosen : null);
		return backToTutor(subjectId, topicId, redirect);
	}

	// Choose another unlocked tutor.
	@PostMapping("/student/tutor/choose")
	public String choose(@RequestParam String tutor, @RequestParam(required = false) Long subjectId,
			@RequestParam(required = false) Long topicId, Authentication authentication, RedirectAttributes redirect) {
		rewards.chooseTutor(StudentPrincipal.idOf(authentication), Tutor.fromCode(tutor));
		return backToTutor(subjectId, topicId, redirect);
	}

	private String backToTutor(Long subjectId, Long topicId, RedirectAttributes redirect) {
		if (subjectId != null) redirect.addAttribute("subjectId", subjectId);
		if (topicId != null) redirect.addAttribute("topicId", topicId);
		return "redirect:/student/tutor";
	}
}
