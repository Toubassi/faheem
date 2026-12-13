package com.axsos.faheem.controllers;

import java.util.EnumMap;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.axsos.faheem.config.StudentPrincipal;
import com.axsos.faheem.models.ShopItem;
import com.axsos.faheem.models.Tutor;
import com.axsos.faheem.services.StudentRewardsService;

// The gold shop: fun classroom items from the teacher and AI tutor skins.
@Controller
public class StudentShopController {
	private final StudentRewardsService rewardsService;

	public StudentShopController(StudentRewardsService rewardsService) {
		this.rewardsService = rewardsService;
	}

	@GetMapping("/student/shop")
	public String shop(Authentication authentication, Model model) {
		Long studentId = StudentPrincipal.idOf(authentication);
		var items = List.of(ShopItem.values());
		model.addAttribute("classroomItems", items.stream().filter(item -> !item.isSkin()).toList());
		model.addAttribute("tutorSkins", items.stream().filter(ShopItem::isSkin)
				.collect(Collectors.groupingBy(ShopItem::getTutor, () -> new EnumMap<>(Tutor.class), Collectors.toList())));
		model.addAttribute("owned", rewardsService.ownedSkins(studentId));
		model.addAttribute("unlockedTutors", rewardsService.tutorLook(studentId).unlocked());
		model.addAttribute("purchases", rewardsService.purchases(studentId));
		return "student-shop";
	}

	@PostMapping("/student/shop")
	public String buy(@RequestParam String item, Authentication authentication, RedirectAttributes redirect) {
		ShopItem chosen = ShopItem.fromCode(item);
		if (chosen == null) {
			redirect.addFlashAttribute("error", "That item is not in the shop.");
			return "redirect:/student/shop";
		}
		String problem = rewardsService.buy(StudentPrincipal.idOf(authentication), chosen);
		if (problem != null) {
			redirect.addFlashAttribute("error", problem);
		} else {
			redirect.addFlashAttribute("status", chosen.isSkin()
					? "Your AI tutor is now wearing the " + chosen.getLookName() + " look."
					: "Your teacher will see your request for " + chosen.getTitle() + ".");
			redirect.addFlashAttribute("goldPop", -chosen.getCost());
		}
		return "redirect:/student/shop";
	}

	// Choose which bought skin the AI tutor wears ("" for the everyday look).
	// subjectId keeps the open chat on the page after the change.
	@PostMapping("/student/tutor/skin")
	public String wear(@RequestParam(defaultValue = "") String skin, @RequestParam(required = false) Long subjectId,
			Authentication authentication, RedirectAttributes redirect) {
		ShopItem chosen = ShopItem.fromCode(skin);
		rewardsService.wearSkin(StudentPrincipal.idOf(authentication), chosen != null && chosen.isSkin() ? chosen : null);
		return backToTutor(subjectId, redirect);
	}

	// Choose another unlocked tutor.
	@PostMapping("/student/tutor/choose")
	public String choose(@RequestParam String tutor, @RequestParam(required = false) Long subjectId,
			Authentication authentication, RedirectAttributes redirect) {
		rewardsService.chooseTutor(StudentPrincipal.idOf(authentication), Tutor.fromCode(tutor));
		return backToTutor(subjectId, redirect);
	}

	private String backToTutor(Long subjectId, RedirectAttributes redirect) {
		if (subjectId != null) redirect.addAttribute("subjectId", subjectId);
		return "redirect:/student/tutor";
	}
}
