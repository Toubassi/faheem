package com.axsos.faheem.models;

// The four AI tutors a student can chat with. A fixed list in code, like
// ShopItem and Theme, so no table is needed. Kareem and Maryam are free;
// Sara and Adam unlock when the student earns the named badge.
// The picture is /images/tutors/<code>.jpg (the tutor's everyday look).
public enum Tutor {
	KAREEM("Kareem", null),
	MARYAM("Maryam", null),
	SARA("Sara", "On fire"),
	ADAM("Adam", "Quiz regular");

	private final String title;
	private final String unlockBadge;

	Tutor(String title, String unlockBadge) {
		this.title = title;
		this.unlockBadge = unlockBadge;
	}

	public String getCode() { return name(); }
	public String getTitle() { return title; }
	public String getUnlockBadge() { return unlockBadge; }
	public String getImage() { return "/images/tutors/" + name().toLowerCase() + ".jpg"; }

	// Kareem for a missing or unknown code, so an edited value never breaks a page.
	public static Tutor fromCode(String code) {
		for (Tutor tutor : values()) {
			if (tutor.name().equals(code)) return tutor;
		}
		return KAREEM;
	}
}
