package com.axsos.faheem.services;

import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.axsos.faheem.models.Student;
import com.axsos.faheem.repositories.StudentRepository;

@Service
public class DailyChallengeService {
    private static final int BONUS_XP = 10;
    private static final List<Question> QUESTIONS = List.of(
            new Question("What is three quarters of 20?", List.of("12", "15", "16", "18"), 1),
            new Question("Which planet is closest to the Sun?", List.of("Venus", "Earth", "Mars", "Mercury"), 3),
            new Question("How many degrees are in a right angle?", List.of("90", "45", "120", "180"), 0),
            new Question("Which gas do plants take in for photosynthesis?", List.of("Oxygen", "Nitrogen", "Carbon dioxide", "Helium"), 2),
            new Question("Which word is closest in meaning to enormous?", List.of("Tiny", "Huge", "Quick", "Silent"), 1),
            new Question("What number comes next: 2, 4, 8, 16?", List.of("18", "20", "24", "32"), 3),
            new Question("Which ocean is the largest?", List.of("Pacific", "Atlantic", "Indian", "Arctic"), 0),
            new Question("What is the perimeter of a square with 6 cm sides?", List.of("12 cm", "18 cm", "24 cm", "36 cm"), 2),
            new Question("What is the name for water vapor cooling into liquid?", List.of("Evaporation", "Condensation", "Freezing", "Melting"), 1),
            new Question("Which instrument measures temperature?", List.of("Compass", "Barometer", "Ruler", "Thermometer"), 3),
            new Question("How many minutes are in two and a half hours?", List.of("150", "120", "130", "180"), 0),
            new Question("Which material is usually the best conductor of electricity?", List.of("Rubber", "Glass", "Copper", "Dry wood"), 2));

    private final StudentRepository students;
    private final ZoneId zone;

    public DailyChallengeService(StudentRepository students,
            @Value("${faheem.daily-challenge.zone:Asia/Jerusalem}") String zone) {
        this.students = students;
        this.zone = ZoneId.of(zone);
    }

    public Challenge today(Long studentId) {
        Student student = students.findById(studentId).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Student not found."));
        ZonedDateTime now = ZonedDateTime.now(zone);
        return view(student, now, question(now.toLocalDate()));
    }

    @Transactional
    public Challenge answer(Long studentId, String date, int choice) {
        // The same row lock protects XP from concurrent practice, assessments, and challenge answers.
        Student student = students.findLockedById(studentId).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Student not found."));
        ZonedDateTime now = ZonedDateTime.now(zone);
        LocalDate today = now.toLocalDate();
        Question question = question(today);
        if (choice < 0 || choice >= question.choices().size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a valid answer.");
        }
        if (today.toString().equals(date) && student.dailyChallengeResult(today) == null) {
            boolean correct = choice == question.correctChoice();
            student.recordDailyChallenge(today, correct);
            if (correct) student.setTotalXp(student.getTotalXp() + BONUS_XP);
        }
        return view(student, now, question);
    }

    private Challenge view(Student student, ZonedDateTime now, Question question) {
        LocalDate today = now.toLocalDate();
        Boolean correct = student.dailyChallengeResult(today);
        long refreshAfterMs = Duration.between(now, today.plusDays(1).atStartOfDay(zone)).toMillis();
        return new Challenge(today.toString(), question.prompt(), question.choices(), correct, BONUS_XP,
                student.getTotalXp(), student.getLevel(), refreshAfterMs);
    }

    private Question question(LocalDate date) {
        long cycle = Math.floorDiv(date.toEpochDay(), QUESTIONS.size());
        int index = Math.floorMod(date.toEpochDay(), QUESTIONS.size());
        List<Question> deck = shuffled(cycle);
        // Swap the opening two if a new deck would repeat the previous day's question.
        if (index < 2 && deck.getFirst().equals(shuffled(cycle - 1).getLast())) {
            Collections.swap(deck, 0, 1);
        }
        return deck.get(index);
    }

    private List<Question> shuffled(long cycle) {
        List<Question> deck = new ArrayList<>(QUESTIONS);
        Collections.shuffle(deck, new Random(cycle));
        return deck;
    }

    private record Question(String prompt, List<String> choices, int correctChoice) {}

    public record Challenge(String date, String prompt, List<String> choices, Boolean correct, int bonusXp,
            int totalXp, int level, long refreshAfterMs) {}
}
