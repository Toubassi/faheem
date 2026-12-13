package com.axsos.faheem.services;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.axsos.faheem.models.PracticeActivity;
import com.axsos.faheem.models.StudentProgress;
import com.axsos.faheem.models.Subject;
import com.axsos.faheem.repositories.PracticeActivityRepository;
import com.axsos.faheem.repositories.QuizAttemptRepository;
import com.axsos.faheem.repositories.StudentProgressRepository;
import com.axsos.faheem.repositories.StudentRepository;

@Service
public class StudentActivityService {
    // XP for one right practice answer
    public static final int PRACTICE_XP = 5;

    private final StudentRepository studentRepo;
    private final StudentProgressRepository studentProgressRepo;
    private final PracticeActivityRepository practiceActivityRepo;
    private final QuizAttemptRepository quizAttemptRepo;
    private final Clock clock;

    public StudentActivityService(StudentRepository studentRepo, StudentProgressRepository studentProgressRepo,
            PracticeActivityRepository practiceActivityRepo, QuizAttemptRepository quizAttemptRepo, Clock clock) {
        this.studentRepo = studentRepo;
        this.studentProgressRepo = studentProgressRepo;
        this.practiceActivityRepo = practiceActivityRepo;
        this.quizAttemptRepo = quizAttemptRepo;
        this.clock = clock;
    }

    // Lock the student so concurrent practice answers cannot overwrite XP or subject statistics.
    @Transactional
    public int completePractice(Long studentId, Subject subject, boolean correct) {
        var student = studentRepo.findLockedById(studentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found."));
        if (student.getAssignedSubjects().stream().noneMatch(item -> item.getId().equals(subject.getId()))) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Subject is not assigned.");
        }
        int xp = correct ? PRACTICE_XP : 0;
        student.addXp(xp, java.time.LocalDate.now(clock));
        practiceActivityRepo.save(new PracticeActivity(student, LocalDateTime.now(clock)));
        StudentProgress record = studentProgressRepo.findByStudentIdAndSubjectId(studentId, subject.getId())
                .orElseGet(StudentProgress::new);
        record.setStudent(student);
        record.setSubject(subject);
        record.record(correct ? 100 : 0);
        studentProgressRepo.save(record);
        return xp;
    }

    // Every day the student practised, finished an assessment, answered a
    // daily challenge, or just opened Faheem (the current run of visits).
    // The streak number and the "Your week" days both use this one list, so
    // they always agree.
    private Set<LocalDate> activeDates(Long studentId) {
        var dates = new HashSet<>(practiceActivityRepo.activeDates(studentId));
        dates.addAll(quizAttemptRepo.activeDates(studentId));
        dates.addAll(studentRepo.challengeDates(studentId));
        studentRepo.findById(studentId).ifPresent(student -> dates.addAll(student.visitDays()));
        return dates;
    }

    // Count consecutive active calendar days, with today still available if the last activity was yesterday.
    @Transactional(readOnly = true)
    public int streak(Long studentId) {
        var dates = activeDates(studentId);
        LocalDate date = LocalDate.now(clock);
        if (!dates.contains(date)) date = date.minusDays(1);
        int streak = 0;
        while (dates.contains(date)) {
            streak++;
            date = date.minusDays(1);
        }
        return streak;
    }

    // The dashboard's "This week" row: Monday to Sunday of the current week,
    // with the days the student was active lit up.
    @Transactional(readOnly = true)
    public List<WeekDay> thisWeek(Long studentId) {
        var dates = activeDates(studentId);
        LocalDate today = LocalDate.now(clock);
        LocalDate monday = today.with(DayOfWeek.MONDAY);
        List<WeekDay> week = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            LocalDate day = monday.plusDays(i);
            String name = day.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
            week.add(new WeekDay(name.substring(0, 1), name, dates.contains(day), day.equals(today)));
        }
        return week;
    }

    public record WeekDay(String letter, String name, boolean active, boolean today) {}

    // The longest run of active days ever, so a streak badge stays earned
    // after the current streak ends.
    @Transactional(readOnly = true)
    public int longestStreak(Long studentId) {
        var dates = activeDates(studentId);
        int longest = 0;
        for (LocalDate day : dates) {
            // only count from the first day of each run
            if (dates.contains(day.minusDays(1))) continue;
            int run = 0;
            while (dates.contains(day.plusDays(run))) run++;
            longest = Math.max(longest, run);
        }
        return longest;
    }
}
