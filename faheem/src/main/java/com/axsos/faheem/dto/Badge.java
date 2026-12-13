package com.axsos.faheem.dto;

// A badge on the student dashboard. Badges are not stored: they are worked
// out each time from data the app already keeps (streaks, quiz attempts,
// XP and daily challenges).
// progress and target drive the "next badge" bar, e.g. 1 of 3 challenges;
// progressText is the same thing in words.
public record Badge(String icon, String name, String description, int progress, int target, String progressText) {

    public boolean earned() {
        return progress >= target;
    }

    // 0 to 100, for the progress bar.
    public int percent() {
        return (int) Math.min(100, Math.round(progress * 100.0 / target));
    }
}
