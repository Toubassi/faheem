package com.axsos.faheem.models;

// What the shop sells. A fixed list in code, like Theme, so no table is needed
// for the items themselves; only purchases are saved (ShopPurchase).
// A "skin" item changes how the AI tutor looks once bought.
public enum ShopItem {
	BATHROOM_PASS("🚻", "Bathroom pass", "Ask the teacher to go to the bathroom", 30, false),
	TEACHER_JOKE("😂", "Teacher tells a joke", "Your teacher tells the class a joke", 25, false),
	SEAT_SWAP("🪑", "Sit with a friend", "Sit next to a friend for one lesson", 40, false),
	EXAM_HINT("💡", "Exam hint", "One hint from the teacher in your next exam", 60, false),
	SKIN_HERO("🦸", "Caped Hero tutor", "Your AI tutor wears a cape", 80, true),
	SKIN_PRINCESS("👸", "Princess tutor", "Your AI tutor wears a crown", 80, true),
	SKIN_ASTRONAUT("🧑‍🚀", "Astronaut tutor", "Your AI tutor flies to space", 80, true),
	SKIN_NINJA("🥷", "Ninja tutor", "Your AI tutor moves like a ninja", 80, true),
	SKIN_WIZARD("🧙", "Wizard tutor", "Your AI tutor casts clever spells", 80, true);

	private final String emoji;
	private final String title;
	private final String description;
	private final int cost;
	private final boolean skin;

	ShopItem(String emoji, String title, String description, int cost, boolean skin) {
		this.emoji = emoji;
		this.title = title;
		this.description = description;
		this.cost = cost;
		this.skin = skin;
	}

	public String getCode() { return name(); }
	public String getEmoji() { return emoji; }
	public String getTitle() { return title; }
	public String getDescription() { return description; }
	public int getCost() { return cost; }
	public boolean isSkin() { return skin; }

	// null for an unknown code, so a stale or edited value never breaks a page
	public static ShopItem fromCode(String code) {
		for (ShopItem item : values()) {
			if (item.name().equals(code)) return item;
		}
		return null;
	}
}
