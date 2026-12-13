package com.axsos.faheem.services;

import java.time.Clock;
import java.time.LocalDate;
import java.time.Month;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.axsos.faheem.models.Subject;
import com.axsos.faheem.repositories.QuizAttemptRepository;
import com.axsos.faheem.repositories.QuizAttemptRepository.SubjectScore;

/*
 * Monthly average assessment scores over one school year, for charts.
 *
 * Only real attempts are used. A month with no attempt has no point (null),
 * and a series with no attempt at all is flagged empty so the page can say
 * "no results yet" instead of drawing a fake line.
 */
@Service
public class SchoolYearProgressService {

    // SVG drawing box used by the teacher's chart (see teacher-student-details.jsp)
    public static final int CHART_WIDTH = 640;
    public static final int CHART_HEIGHT = 240;
    private static final int LEFT = 44;
    private static final int RIGHT = 16;
    private static final int TOP = 16;
    private static final int BOTTOM = 32;

    private final QuizAttemptRepository quizAttemptRepo;
    private final Month firstMonth;
    private final Clock clock;

    public SchoolYearProgressService(QuizAttemptRepository quizAttemptRepo,
            @Value("${faheem.school-year.start-month:9}") int firstMonth, Clock clock) {
        this.quizAttemptRepo = quizAttemptRepo;
        this.firstMonth = Month.of(firstMonth);
        this.clock = clock;
    }

    /*
     * One chart with an "Overall" series (every attempt in the given
     * subjects) and one series per subject. The page shows Overall first and
     * a dropdown switches to a subject on the same chart.
     */
    public Chart chart(Long studentId, List<Subject> subjects, Integer requestedYear) {
        LocalDate now = LocalDate.now(clock);
        int latest = now.getMonthValue() < firstMonth.getValue() ? now.getYear() - 1 : now.getYear();
        int year = requestedYear == null || requestedYear < 1900 || requestedYear > latest ? latest : requestedYear;
        YearMonth start = YearMonth.of(year, firstMonth);
        List<SubjectScore> scores = quizAttemptRepo.schoolYearScores(studentId, start.atDay(1).atStartOfDay(),
                start.plusYears(1).atDay(1).atStartOfDay());

        Set<Long> subjectIds = new HashSet<>();
        for (Subject subject : subjects) subjectIds.add(subject.getId());

        List<String> months = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            months.add(start.plusMonths(i).getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH));
        }

        List<Series> series = new ArrayList<>();
        series.add(series("all", "Overall average", start, scores, subjectIds));
        for (Subject subject : subjects) {
            series.add(series(String.valueOf(subject.getId()), subject.getName(), start, scores,
                    Set.of(subject.getId())));
        }
        String label = firstMonth == Month.JANUARY ? Integer.toString(year) : year + "–" + (year + 1);
        return new Chart(year, latest, label, months, series);
    }

    private Series series(String key, String name, YearMonth start, List<SubjectScore> scores, Set<Long> subjectIds) {
        int[] totals = new int[12];
        int[] counts = new int[12];
        for (SubjectScore score : scores) {
            if (!subjectIds.contains(score.getSubjectId())) continue;
            int index = (int) start.until(YearMonth.from(score.getCompletedAt()), java.time.temporal.ChronoUnit.MONTHS);
            if (index < 0 || index > 11) continue;
            totals[index] += score.getScore();
            counts[index]++;
        }
        List<Point> points = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        int attempts = 0;
        double step = (CHART_WIDTH - LEFT - RIGHT) / 11.0;
        for (int i = 0; i < 12; i++) {
            attempts += counts[i];
            Long average = counts[i] == 0 ? null : Math.round(totals[i] / (double) counts[i]);
            int x = (int) Math.round(LEFT + i * step);
            int y = average == null ? 0 : (int) Math.round(TOP + (100 - average) * (CHART_HEIGHT - TOP - BOTTOM) / 100.0);
            points.add(new Point(i, average, counts[i], x, y));
            if (average != null) line.append(line.isEmpty() ? "" : " ").append(x).append(',').append(y);
        }
        return new Series(key, name, points, line.toString(), attempts);
    }

    public record Chart(int year, int latest, String label, List<String> months, List<Series> series) {}

    // line is the SVG "points" attribute: only months that have a result.
    public record Series(String key, String name, List<Point> points, String line, int attempts) {
        public boolean isEmpty() { return attempts == 0; }
    }

    public record Point(int index, Long average, int count, int x, int y) {}
}
