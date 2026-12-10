package com.axsos.faheem.services;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.axsos.faheem.models.*;
import com.axsos.faheem.repositories.*;

@Service
public class AssessmentSubmissionService {
    private final QuestionRepository questions;
    private final QuizAttemptRepository attempts;
    private final StudentRepository students;
    private final StudentProgressRepository progress;

    public AssessmentSubmissionService(QuestionRepository questions, QuizAttemptRepository attempts,
            StudentRepository students, StudentProgressRepository progress) {
        this.questions = questions;
        this.attempts = attempts;
        this.students = students;
        this.progress = progress;
    }

    @Transactional(readOnly = true)
    public List<Subject> getAssignedSubjects(Long studentId) {
        return List.copyOf(students.findWithDashboardDetailsById(studentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found."))
                .getAssignedSubjects());
    }

    @Transactional(readOnly = true)
    public List<Question> getAssessmentQuestions(Long subjectId, Long studentId) {
        if (getAssignedSubjects(studentId).stream().noneMatch(subject -> subject.getId().equals(subjectId))) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Subject not found.");
        }
        List<Question> available = questions.findLegacyAssessmentQuestions(subjectId);
        if (available.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No assessment questions available.");
        return available;
    }

    public QuizAttempt findExistingAttempt(String token, Long studentId) {
        return attempts.findBySubmissionTokenAndStudentId(token, studentId).orElse(null);
    }

    @Transactional
    public QuizAttempt submitAssessment(Long subjectId, Long studentId, String token, List<Long> questionIds,
            Map<String, String> submittedAnswers) {
        Student student = students.findLockedById(studentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found."));
        QuizAttempt existing = findExistingAttempt(token, studentId);
        if (existing != null) {
            if (!existing.getSubject().getId().equals(subjectId)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid assessment subject.");
            }
            return existing;
        }
        Subject subject = student.getAssignedSubjects().stream().filter(item -> item.getId().equals(subjectId)).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Subject not found."));
        if (questionIds.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No questions to grade.");

        QuizAttempt attempt = new QuizAttempt();
        attempt.setStudent(student);
        attempt.setSubject(subject);
        attempt.setSubmissionToken(token);
        List<StudentAnswer> answers = new ArrayList<>();
        for (Long id : questionIds) {
            Question question = questions.findById(id)
                    .filter(item -> item.getTopic().getSubject().getId().equals(subjectId))
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Assessment question no longer available."));
            String submitted = submittedAnswers.get("answer_" + id);
            // Only the server-owned sitting can mark an expired question with a dash.
            if (submitted == null || !submitted.matches("[ABCD-]")) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Please answer every question.");
            }
            var answer = new StudentAnswer();
            answer.setQuestion(question);
            answer.setQuizAttempt(attempt);
            answer.setSelectedAnswer(submitted);
            answer.setCorrect(submitted.equals(question.getCorrectAnswer()));
            answers.add(answer);
        }

        int correct = (int) answers.stream().filter(StudentAnswer::isCorrect).count();
        int xp = correct * 5;
        attempt.setScore((int) Math.round(correct * 100.0 / answers.size()));
        attempt.setTotalQuestions(answers.size());
        attempt.setCorrectAnswers(correct);
        attempt.setXpEarned(xp);
        attempt.setCompletedAt(LocalDateTime.now());
        attempt.setAnswers(answers);
        student.setTotalXp(student.getTotalXp() + xp);

        Map<Topic, List<StudentAnswer>> byTopic = answers.stream()
                .collect(Collectors.groupingBy(answer -> answer.getQuestion().getTopic()));
        byTopic.forEach((topic, results) -> {
            StudentProgress record = progress.findByStudentIdAndTopicId(studentId, topic.getId()).orElseGet(StudentProgress::new);
            record.setStudent(student);
            record.setTopic(topic);
            long earned = results.stream().filter(StudentAnswer::isCorrect).count();
            // Average this exam's topic score with earlier measured activities.
            int previous = record.getCompletedActivities();
            double scoreForTopic = earned * 100.0 / results.size();
            record.setMasteryPercentage((int) Math.round((record.getMasteryPercentage() * (double) previous
                    + scoreForTopic) / (previous + 1)));
            record.setCompletedActivities(previous + 1);
            progress.save(record);
        });
        return attempts.save(attempt);
    }
}
