package com.axsos.faheem.services;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;

import com.axsos.faheem.models.DailyTriviaQuestion;
import com.axsos.faheem.models.Student;
import com.axsos.faheem.repositories.DailyTriviaQuestionRepository;
import com.axsos.faheem.repositories.StudentRepository;

@Service
public class DailyChallengeService {
    private static final int BONUS_XP = 10;
    private final StudentRepository students;
    private final DailyTriviaQuestionRepository questions;
    private final OpenTriviaService trivia;
    private final StudentActivityService activity;
    private final TransactionTemplate transaction;
    private final Clock clock;

    public DailyChallengeService(StudentRepository students, DailyTriviaQuestionRepository questions,
            OpenTriviaService trivia, StudentActivityService activity, TransactionTemplate transaction, Clock clock) {
        this.students = students;
        this.questions = questions;
        this.trivia = trivia;
        this.activity = activity;
        this.transaction = transaction;
        this.clock = clock;
    }

    public Challenge today(Long studentId) {
        Student student = students.findById(studentId).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Student not found."));
        ZonedDateTime now = ZonedDateTime.now(clock);
        return view(student, now, question(now.toLocalDate()));
    }

    public Challenge answer(Long studentId, String date, int choice) {
        if (choice < 0 || choice >= 4) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a valid answer.");
        }
        ZonedDateTime now = ZonedDateTime.now(clock);
        LocalDate today = now.toLocalDate();
        DailyTriviaQuestion question = question(today);
        // Commit the first answer and XP together under the same lock used by practice and assessments.
        Challenge result = transaction.execute(status -> {
            Student student = students.findLockedById(studentId).orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Student not found."));
            if (!LocalDate.now(clock).equals(today)) return null;
            if (today.toString().equals(date) && student.dailyChallengeResult(today) == null) {
                boolean correct = choice == question.correctIndex();
                student.recordDailyChallenge(today, correct);
                if (correct) student.setTotalXp(student.getTotalXp() + BONUS_XP);
            }
            return view(student, now, question);
        });
        return result == null ? today(studentId) : result;
    }

    private Challenge view(Student student, ZonedDateTime openedAt, DailyTriviaQuestion question) {
        LocalDate today = openedAt.toLocalDate();
        long refreshAfterMs = Duration.between(ZonedDateTime.now(clock), today.plusDays(1).atStartOfDay(clock.getZone())).toMillis();
        return new Challenge(today.toString(), question.prompt(), question.choices(), student.dailyChallengeResult(today),
                BONUS_XP, student.getTotalXp(), student.getLevel(), activity.streak(student.getId()), refreshAfterMs);
    }

    private synchronized DailyTriviaQuestion question(LocalDate date) {
        var existing = questions.findById(date);
        if (existing.isPresent()) return existing.get();

        String previous = questions.findById(date.minusDays(1)).map(DailyTriviaQuestion::prompt).orElse("");
        var next = trivia.next();
        while (next.isPresent() && next.get().prompt().equalsIgnoreCase(previous)) {
            next = trivia.next();
        }
        var item = next.orElseThrow(() -> new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE, "Today's trivia question is temporarily unavailable."));
        try {
            return questions.saveAndFlush(new DailyTriviaQuestion(date, item.prompt(), item.choices(), item.correctIndex()));
        } catch (DataIntegrityViolationException race) {
            // A second server can win the date's primary-key insert while this server is fetching trivia.
            return questions.findById(date).orElseThrow(() -> race);
        }
    }

    public record Challenge(String date, String prompt, List<String> choices, Boolean correct, int bonusXp,
            int totalXp, int level, int streak, long refreshAfterMs) {}
}
