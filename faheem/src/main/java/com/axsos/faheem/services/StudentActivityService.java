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
import com.axsos.faheem.models.Topic;
import com.axsos.faheem.repositories.PracticeActivityRepository;
import com.axsos.faheem.repositories.QuizAttemptRepository;
import com.axsos.faheem.repositories.StudentProgressRepository;
import com.axsos.faheem.repositories.StudentRepository;

@Service
public class StudentActivityService {
    private final StudentRepository students;
    private final StudentProgressRepository progress;
    private final PracticeActivityRepository practice;
    private final QuizAttemptRepository exams;
    private final Clock clock;

    public StudentActivityService(StudentRepository students, StudentProgressRepository progress,
            PracticeActivityRepository practice, QuizAttemptRepository exams, Clock clock) {
        this.students = students;
        this.progress = progress;
        this.practice = practice;
        this.exams = exams;
        this.clock = clock;
    }

    // Lock the student so concurrent exams and practice cannot overwrite XP or topic statistics.
    @Transactional
    public int completePractice(Long studentId, Topic topic, boolean correct) {
        var student = students.findLockedById(studentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found."));
        if (student.getAssignedSubjects().stream().noneMatch(subject -> subject.getId().equals(topic.getSubject().getId()))) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Subject is not assigned.");
        }
        int xp = correct ? 5 : 0;
        student.addXp(xp, java.time.LocalDate.now(clock));
        practice.save(new PracticeActivity(student, LocalDateTime.now(clock)));
        var record = progress.findByStudentIdAndTopicId(studentId, topic.getId()).orElseGet(StudentProgress::new);
        record.setStudent(student);
        record.setTopic(topic);
        int count = record.getCompletedActivities();
        record.setMasteryPercentage((int) Math.round((record.getMasteryPercentage() * (double) count
                + (correct ? 100 : 0)) / (count + 1)));
        record.setCompletedActivities(count + 1);
        progress.save(record);
        return xp;
    }

    // Every day the student practised, finished an assessment, answered a
    // daily challenge, or just opened Faheem (the current run of visits).
    // The streak number and the "Your week" days both use this one list, so
    // they always agree.
    private Set<LocalDate> activeDates(Long studentId) {
        var dates = new HashSet<>(practice.activeDates(studentId));
        dates.addAll(exams.activeDates(studentId));
        dates.addAll(students.challengeDates(studentId));
        students.findById(studentId).ifPresent(student -> dates.addAll(student.visitDays()));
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
