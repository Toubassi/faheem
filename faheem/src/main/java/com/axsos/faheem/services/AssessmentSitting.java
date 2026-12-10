package com.axsos.faheem.services;

import java.io.Serializable;
import java.time.Instant;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class AssessmentSitting implements Serializable {
    public static final int QUESTION_COUNT = 10;
    public static final int QUESTION_SECONDS = 60;
    public static final int WARNING_SECONDS = 10;
    public static final String UNANSWERED = "-";

    public final String token;
    public final Long studentId;
    public final Long subjectId;
    public final String title;
    public final String retryPath;
    public final List<Long> questions;
    private final Map<String, String> answers = new LinkedHashMap<>();
    private Instant questionDeadline;
    private Instant warningDeadline;
    private boolean abandoned;

    public AssessmentSitting(String token, Long studentId, Long subjectId, String title, String retryPath,
            List<Long> questions, Instant now) {
        this.token = token;
        this.studentId = studentId;
        this.subjectId = subjectId;
        this.title = title;
        this.retryPath = retryPath;
        this.questions = List.copyOf(questions);
        this.questionDeadline = now.plusSeconds(QUESTION_SECONDS);
    }

    // Page reloads keep the original deadlines. Repeat warnings cannot extend the grace period.
    public void presence(boolean away, Instant now) {
        if (abandoned(now) || finished()) return;
        if (!away) {
            warningDeadline = null;
        } else if (warningDeadline == null) {
            warningDeadline = now.plusSeconds(WARNING_SECONDS);
        }
    }

    // Record exactly one answer for the current question. The server decides whether it was in time.
    public boolean accept(int index, String answer, Instant now) {
        if (abandoned(now) || finished() || warningDeadline != null || index != answers.size()) return false;
        boolean expired = !now.isBefore(questionDeadline);
        if (!expired && (answer == null || !answer.matches("[ABCD]"))) return false;
        answers.put("answer_" + questions.get(index), expired ? UNANSWERED : answer);
        questionDeadline = now.plusSeconds(QUESTION_SECONDS);
        return true;
    }

    // Server-side expiration also applies when JavaScript is paused or the page is reloaded.
    public boolean abandoned(Instant now) {
        if (!finished() && warningDeadline != null && !now.isBefore(warningDeadline)) abandoned = true;
        return abandoned;
    }

    public boolean finished() { return answers.size() == questions.size(); }
    public int index() { return answers.size(); }
    public Map<String, String> answers() { return Map.copyOf(answers); }
    public long questionMillis(Instant now) { return remaining(questionDeadline, now); }
    public long warningMillis(Instant now) { return warningDeadline == null ? -1 : remaining(warningDeadline, now); }

    private long remaining(Instant deadline, Instant now) {
        return Math.max(0, Duration.between(now, deadline).toMillis());
    }
}
