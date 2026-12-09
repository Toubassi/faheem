package com.axsos.faheem.models;

public enum QuestionSource {
	MANUAL, GEMINI, OPENTDB, LEGACY_AI;

	// Keep questions written by retired providers readable.
	static QuestionSource fromStored(String stored) {
		for (QuestionSource source : values()) {
			if (source.name().equals(stored)) return source;
		}
		return LEGACY_AI;
	}
}
