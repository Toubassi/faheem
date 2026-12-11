package com.axsos.faheem.models;

/**
 * The themes a student can choose. Every theme is open to everyone -
 * there are no levels or unlocks.
 *
 * This is an enum rather than a database table for the same reason
 * a fixed enum is: the list only changes when a developer adds a palette to
 * themes.css, never while the app is running. Theme.values() gives the
 * picker page every option with no query at all.
 *
 * The id must match the [data-theme="..."] selector in themes.css.
 */
public enum Theme {

	AUTO ("auto",  "Match my device", "Follows your device's light or dark setting."),
	LIGHT("light", "Light",           "Lavender paper, violet ink."),
	DARK ("dark",  "Dark",            "The same palette after sunset.");

	private final String id;
	private final String label;
	private final String blurb;

	Theme(String id, String label, String blurb) {
		this.id = id;
		this.label = label;
		this.blurb = blurb;
	}

	public String getId() { return id; }
	public String getLabel() { return label; }
	public String getBlurb() { return blurb; }

	/**
	 * Turns a stored id back into a Theme.
	 *
	 * Falls back to AUTO rather than throwing, so a row written before a
	 * palette was renamed, or by hand in MySQL, can never break a page.
	 */
	public static Theme fromId(String id) {
		if (id != null) {
			for (Theme theme : values()) {
				if (theme.id.equalsIgnoreCase(id)) {
					return theme;
				}
			}
		}
		return AUTO;
	}
}
