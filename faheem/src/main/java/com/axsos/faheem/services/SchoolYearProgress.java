package com.axsos.faheem.services;

import java.time.LocalDate;
import java.time.Month;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.axsos.faheem.models.Subject;
import com.axsos.faheem.repositories.QuizAttemptRepository;
import com.axsos.faheem.repositories.QuizAttemptRepository.SubjectScore;

@Service
public class SchoolYearProgress {
    private final QuizAttemptRepository attempts;
    private final Month firstMonth;

    public SchoolYearProgress(QuizAttemptRepository attempts, @Value("${faheem.school-year.start-month:9}") int firstMonth) {
        this.attempts = attempts;
        this.firstMonth = Month.of(firstMonth);
    }

    public Chart chart(Long studentId, List<Subject> subjects, Integer requestedYear) {
        LocalDate now = LocalDate.now();
        int latest = now.getMonthValue() < firstMonth.getValue() ? now.getYear() - 1 : now.getYear();
        int year = requestedYear == null || requestedYear < 1900 || requestedYear > latest ? latest : requestedYear;
        YearMonth start = YearMonth.of(year, firstMonth);
        var scores = attempts.schoolYearScores(studentId, start.atDay(1).atStartOfDay(),
                start.plusYears(1).atDay(1).atStartOfDay());
        Map<Long, Map<YearMonth, IntSummaryStatistics>> monthly = scores.stream().collect(Collectors.groupingBy(
                SubjectScore::getSubjectId, Collectors.groupingBy(score -> YearMonth.from(score.getCompletedAt()),
                        Collectors.summarizingInt(SubjectScore::getScore))));
        var charts = subjects.stream().map(subject -> new SubjectChart(subject.getName(),
                IntStream.range(0, 12).mapToObj(start::plusMonths).map(month -> {
                    var summary = monthly.getOrDefault(subject.getId(), Map.of()).get(month);
                    return new Point(month.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH),
                            summary == null ? null : Math.round(summary.getAverage()),
                            summary == null ? 0 : summary.getCount());
                }).toList())).toList();
        return new Chart(year, latest, firstMonth == Month.JANUARY ? Integer.toString(year) : year + "–" + (year + 1), charts);
    }

    public record Chart(int year, int latest, String label, List<SubjectChart> subjects) {}
    public record SubjectChart(String subject, List<Point> points) {}
    public record Point(String month, Long average, long count) {}
}
