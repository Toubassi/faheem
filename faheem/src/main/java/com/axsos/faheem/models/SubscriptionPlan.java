package com.axsos.faheem.models;

/*
 * How often a school pays. School stores the id ("MONTHLY") as a plain
 * String, the same way Student and Teacher store their Theme, so a plan
 * can be added later without changing the database column.
 */
public enum SubscriptionPlan {

	MONTHLY("Monthly", 1),
	YEARLY("Yearly", 12);

	private final String label;
	private final int months;

	SubscriptionPlan(String label, int months) {
		this.label = label;
		this.months = months;
	}

	public String getId() { return name(); }
	public String getLabel() { return label; }
	// how many months one payment covers
	public int getMonths() { return months; }

	// null for anything that is not a real plan, so the service can refuse it
	public static SubscriptionPlan fromId(String id) {
		for (SubscriptionPlan plan : values()) {
			if (plan.name().equals(id)) return plan;
		}
		return null;
	}
}
