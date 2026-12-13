package com.axsos.faheem.models;

// What the shop sells. A fixed list in code, like Theme, so no table is needed
// for the items themselves; only purchases are saved (ShopPurchase).
// A "skin" item is a new look for one of the AI tutors (Tutor); its picture
// is /images/tutors/<tutor>-<look>.jpg. A skin of a locked tutor cannot be bought.
public enum ShopItem {
	BATHROOM_PASS("🚻", "Bathroom pass", "Ask the teacher to go to the bathroom", 30, null, null),
	TEACHER_JOKE("😂", "Teacher tells a joke", "Your teacher tells the class a joke", 25, null, null),
	SEAT_SWAP("🪑", "Sit with a friend", "Sit next to a friend for one lesson", 40, null, null),
	EXAM_HINT("💡", "Exam hint", "One hint from the teacher in your next exam", 60, null, null),
	SKIN_KAREEM_NINJA("🥷", "Ninja Kareem", "Kareem in his ninja gear", 80, Tutor.KAREEM, "fantasy"),
	SKIN_KAREEM_ROOFTOP("🌙", "Rooftop Kareem", "Kareem keeps watch over the city", 80, Tutor.KAREEM, "painted"),
	SKIN_MARYAM_WITCH("🧙", "Witch Maryam", "Maryam with her spell book", 80, Tutor.MARYAM, "fantasy"),
	SKIN_MARYAM_WIZARD("📖", "Wizard Maryam", "Maryam reads the old wizard books", 80, Tutor.MARYAM, "painted"),
	SKIN_SARA_PRINCESS("👸", "Princess Sara", "Sara wears her crown", 80, Tutor.SARA, "fantasy"),
	SKIN_SARA_EXPLORER("🗺️", "Explorer Sara", "Sara sets off on an adventure", 80, Tutor.SARA, "painted"),
	SKIN_ADAM_CYBORG("🦾", "Cyborg Adam", "Adam with his robot arm", 80, Tutor.ADAM, "fantasy"),
	SKIN_ADAM_ROBOT("🤖", "Robot Adam", "Adam builds a robot friend", 80, Tutor.ADAM, "painted");

	private final String emoji;
	private final String title;
	private final String description;
	private final int cost;
	private final Tutor tutor;
	private final String look;

	ShopItem(String emoji, String title, String description, int cost, Tutor tutor, String look) {
		this.emoji = emoji;
		this.title = title;
		this.description = description;
		this.cost = cost;
		this.tutor = tutor;
		this.look = look;
	}

	public String getCode() { return name(); }
	public String getEmoji() { return emoji; }
	public String getTitle() { return title; }
	public String getDescription() { return description; }
	public int getCost() { return cost; }
	public boolean isSkin() { return tutor != null; }
	public Tutor getTutor() { return tutor; }
	public String getImage() { return tutor == null ? null : "/images/tutors/" + tutor.name().toLowerCase() + "-" + look + ".jpg"; }

	// null for an unknown code, so a stale or edited value never breaks a page
	public static ShopItem fromCode(String code) {
		for (ShopItem item : values()) {
			if (item.name().equals(code)) return item;
		}
		return null;
	}
}
