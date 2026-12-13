package com.axsos.faheem.services;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.axsos.faheem.models.Assessment;
import com.axsos.faheem.models.Question;
import com.axsos.faheem.models.QuizAttempt;
import com.axsos.faheem.models.Student;
import com.axsos.faheem.models.StudentAnswer;
import com.axsos.faheem.models.StudentProgress;
import com.axsos.faheem.models.Subject;
import com.axsos.faheem.repositories.AssessmentRepository;
import com.axsos.faheem.repositories.QuizAttemptRepository;
import com.axsos.faheem.repositories.StudentProgressRepository;
import com.axsos.faheem.repositories.StudentRepository;
import com.axsos.faheem.repositories.SubjectRepository;

/*
 * The student's side of assessments.
 *
 * The rules, all checked here on the server:
 * - A student sees the published assessments of their assigned subjects.
 * - ONE try per assessment. The try is saved as WAITING for the teacher.
 * - The teacher marks it PASSED or RETAKE (AssessmentReviewService).
 *   RETAKE opens exactly one new try; every try is its own row.
 * - Scoring happens here, never in the browser. The answers, the score and
 *   the time are saved. XP is NOT given now: only when the teacher passes it.
 * - The same form sent twice (double click, back button) is caught by the
 *   submission token and by the one-try rule, so it never makes two tries.
 */
@Service
public class StudentAssessmentService {

    // XP for each right answer, given when the teacher marks the try Passed.
    public static final int XP_PER_CORRECT = 5;

    public static final String NOT_STARTED = "NOT_STARTED";
    public static final String WAITING = "WAITING";
    public static final String PASSED = "PASSED";
    public static final String RETAKE = "RETAKE";

    private final StudentRepository studentRepo;
    private final SubjectRepository subjectRepo;
    private final AssessmentRepository assessmentRepo;
    private final QuizAttemptRepository quizAttemptRepo;
    private final StudentProgressRepository studentProgressRepo;
    private final Clock clock;

    public StudentAssessmentService(StudentRepository studentRepo, SubjectRepository subjectRepo,
            AssessmentRepository assessmentRepo, QuizAttemptRepository quizAttemptRepo,
            StudentProgressRepository studentProgressRepo, Clock clock) {
        this.studentRepo = studentRepo;
        this.subjectRepo = subjectRepo;
        this.assessmentRepo = assessmentRepo;
        this.quizAttemptRepo = quizAttemptRepo;
        this.studentProgressRepo = studentProgressRepo;
        this.clock = clock;
    }

    // One card on the Assessments page: the assessment, where the student is
    // with it, their newest try, how many tries so far, and whether Start shows.
    public record AssessmentCard(Assessment assessment, String state, QuizAttempt latest, int tries, boolean canStart) {
        public int questionCount() { return assessment.getQuestions().size(); }
    }

    public record SubjectGroup(Subject subject, List<AssessmentCard> cards) {}

    // The Assessments page: every assigned subject with its published assessments.
    @Transactional(readOnly = true)
    public List<SubjectGroup> overview(Long studentId) {
        List<Assessment> published = assessmentRepo.findPublishedForStudent(studentId);
        Map<Long, List<AssessmentCard>> bySubject = new LinkedHashMap<>();
        for (Subject subject : subjectRepo.findByStudentsIdOrderByNameAsc(studentId)) {
            bySubject.put(subject.getId(), new ArrayList<>());
        }
        for (Assessment assessment : published) {
            List<AssessmentCard> cards = bySubject.get(assessment.getSubject().getId());
            if (cards != null) cards.add(card(studentId, assessment));
        }
        List<SubjectGroup> groups = new ArrayList<>();
        for (Subject subject : subjectRepo.findByStudentsIdOrderByNameAsc(studentId)) {
            groups.add(new SubjectGroup(subject, bySubject.get(subject.getId())));
        }
        return groups;
    }

    // Every try the student made, newest first (the "Your results" list).
    public List<QuizAttempt> history(Long studentId) {
        return quizAttemptRepo.findByStudentIdOrderByCompletedAtDescIdDesc(studentId);
    }

    private AssessmentCard card(Long studentId, Assessment assessment) {
        List<QuizAttempt> tries = quizAttemptRepo.findByStudentIdAndAssessmentIdOrderByCompletedAtAscIdAsc(
                studentId, assessment.getId());
        QuizAttempt latest = tries.isEmpty() ? null : tries.getLast();
        String state;
        if (latest == null) state = NOT_STARTED;
        else if (latest.isPassed()) state = PASSED;
        else if (latest.isRetake()) state = RETAKE;
        else state = WAITING;   // WAITING, or an old attempt from before reviews
        boolean canStart = NOT_STARTED.equals(state) || RETAKE.equals(state);
        return new AssessmentCard(assessment, state, latest, tries.size(), canStart);
    }

    // The assessment, only if it is published and its subject is assigned to this student.
    public Assessment openAssessment(Long studentId, Long assessmentId) {
        return assessmentRepo.findOnePublishedForStudent(assessmentId, studentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Assessment not found."));
    }

    // Can the student start (or keep going with) this assessment right now?
    @Transactional(readOnly = true)
    public boolean canStart(Long studentId, Long assessmentId) {
        return card(studentId, openAssessment(studentId, assessmentId)).canStart();
    }

    // A fresh token for the form; the same token sent twice finds the first try.
    public String newToken() {
        return UUID.randomUUID().toString();
    }

    /*
     * Scores and saves one try. answers maps "answer_<questionId>" to A, B,
     * C or D; a question left blank is saved as "-" and counts as wrong.
     */
    @Transactional
    public QuizAttempt submit(Long studentId, Long assessmentId, String token, Map<String, String> answers) {
        if (token == null || token.isBlank() || token.length() > 36) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This assessment form is no longer valid.");
        }
        // Lock the student row: two submits at the same moment wait for each other.
        Student student = studentRepo.findLockedById(studentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found."));
        QuizAttempt existing = quizAttemptRepo.findBySubmissionTokenAndStudentId(token, studentId).orElse(null);
        if (existing != null) return existing;

        Assessment assessment = openAssessment(studentId, assessmentId);
        AssessmentCard card = card(studentId, assessment);
        if (!card.canStart()) {
            throw new IllegalStateException(PASSED.equals(card.state())
                    ? "You already passed this assessment."
                    : "You already sent this assessment. Your teacher will review it.");
        }
        if (assessment.getQuestions().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This assessment has no questions.");
        }

        QuizAttempt attempt = new QuizAttempt();
        attempt.setStudent(student);
        attempt.setSubject(assessment.getSubject());
        attempt.setAssessment(assessment);
        attempt.setAttemptNumber(card.tries() + 1);
        attempt.setSubmissionToken(token);
        attempt.setReviewStatus(QuizAttempt.WAITING);

        List<StudentAnswer> saved = new ArrayList<>();
        for (Question question : assessment.getQuestions()) {
            String picked = answers.get("answer_" + question.getId());
            if (picked == null || !picked.matches("[ABCD]")) picked = "-";
            StudentAnswer answer = new StudentAnswer();
            answer.setQuestion(question);
            answer.setQuizAttempt(attempt);
            answer.setSelectedAnswer(picked);
            answer.setCorrect(picked.equals(question.getCorrectAnswer()));
            saved.add(answer);
        }
        int correct = (int) saved.stream().filter(StudentAnswer::isCorrect).count();
        attempt.setAnswers(saved);
        attempt.setTotalQuestions(saved.size());
        attempt.setCorrectAnswers(correct);
        attempt.setScore((int) Math.round(correct * 100.0 / saved.size()));
        // The XP this try is worth; it reaches the student only on Passed.
        attempt.setXpEarned(correct * XP_PER_CORRECT);
        attempt.setCompletedAt(LocalDateTime.now(clock));

        // The subject's mastery is a measurement, so it is updated now.
        StudentProgress progress = studentProgressRepo.findByStudentIdAndSubjectId(studentId, assessment.getSubject().getId())
                .orElseGet(StudentProgress::new);
        progress.setStudent(student);
        progress.setSubject(assessment.getSubject());
        progress.record(attempt.getScore());
        studentProgressRepo.save(progress);
        return quizAttemptRepo.save(attempt);
    }

    public LocalDate today() {
        return LocalDate.now(clock);
    }
}
