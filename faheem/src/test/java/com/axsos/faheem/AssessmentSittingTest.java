package com.axsos.faheem;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import com.axsos.faheem.services.AssessmentSitting;

class AssessmentSittingTest {
    private static final Instant START = Instant.parse("2026-01-01T12:00:00Z");

    // Use explicit times so the server's boundaries can be tested without sleeping.
    private AssessmentSitting sitting() {
        return new AssessmentSitting("fixture", 1L, 1L, "Math", "/retry",
                List.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L), START);
    }

    @Test
    void aTimedOutQuestionCannotReceiveCredit() {
        var exam = sitting();
        assertFalse(exam.accept(0, null, START.plusSeconds(59)));
        assertTrue(exam.accept(0, "A", START.plusSeconds(60)));
        assertEquals("-", exam.answers().get("answer_1"));
        assertFalse(exam.accept(0, "A", START.plusSeconds(61)));
        assertTrue(exam.accept(1, "B", START.plusSeconds(119)));
        assertEquals("B", exam.answers().get("answer_2"));
    }

    @Test
    void warningDoesNotResetAndReturningAfterTenSecondsCannotReviveTheExam() {
        var exam = sitting();
        exam.presence(true, START.plusSeconds(3));
        exam.presence(true, START.plusSeconds(10));
        assertEquals(3000, exam.warningMillis(START.plusSeconds(10)));
        assertFalse(exam.accept(0, "A", START.plusSeconds(11)));
        exam.presence(false, START.plusSeconds(13));
        assertTrue(exam.abandoned(START.plusSeconds(13)));
        assertFalse(exam.accept(0, "A", START.plusSeconds(14)));
    }

    @Test
    void returningDuringTheWarningLetsTheStudentContinueWithTheOriginalDeadline() {
        var exam = sitting();
        exam.presence(true, START.plusSeconds(30));
        exam.presence(false, START.plusSeconds(36));
        assertEquals(-1, exam.warningMillis(START.plusSeconds(36)));
        assertEquals(24000, exam.questionMillis(START.plusSeconds(36)));
        assertTrue(exam.accept(0, "C", START.plusSeconds(58)));
    }
}
