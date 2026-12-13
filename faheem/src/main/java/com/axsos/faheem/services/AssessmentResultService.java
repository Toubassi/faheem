package com.axsos.faheem.services;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.axsos.faheem.models.QuizAttempt;
import com.axsos.faheem.models.StudentAnswer;
import com.axsos.faheem.repositories.QuizAttemptRepository;
import com.axsos.faheem.repositories.StudentAnswerRepository;

// The result page of one try: answers, score and feedback.
@Service
public class AssessmentResultService {

    private final QuizAttemptRepository quizAttemptRepo;
    private final StudentAnswerRepository studentAnswerRepo;
    private final AssessmentFeedbackService feedbackService;

    public AssessmentResultService(QuizAttemptRepository quizAttemptRepo, StudentAnswerRepository studentAnswerRepo,
            AssessmentFeedbackService feedbackService) {
        this.quizAttemptRepo = quizAttemptRepo;
        this.studentAnswerRepo = studentAnswerRepo;
        this.feedbackService = feedbackService;
    }

    // Only the student's own try.
    public QuizAttempt getResult(Long attemptId, Long studentId) {
        return quizAttemptRepo.findByIdAndStudentId(attemptId, studentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Assessment result not found."));
    }

    public List<StudentAnswer> getAnswers(QuizAttempt attempt) {
        return studentAnswerRepo.findByQuizAttemptId(attempt.getId());
    }

    // Plain feedback worked out from the score, used when Gemini is not available.
    public String fallbackFeedback(QuizAttempt attempt) {
        String name = attempt.getStudent().getFirstName();
        if (attempt.getTotalQuestions() == 0) return "There are no answers to look at yet.";
        if (attempt.getScore() >= 80) return "Great work, " + name + "! You know " + attempt.getSubject().getName() + " well.";
        if (attempt.getScore() >= 60) return "Good progress, " + name + ". Look again at the questions you missed below.";
        return name + ", go over the questions you missed below and practise " + attempt.getSubject().getName() + " a little more.";
    }

    // The feedback shown on the page: saved Gemini feedback, or the plain one.
    public String feedback(QuizAttempt attempt) {
        String saved = attempt.getAiAssessment();
        return AiTextService.readable(saved == null || saved.isBlank() ? fallbackFeedback(attempt) : saved);
    }

    // Asks Gemini once per try and saves the answer, so the page never asks twice.
    public String generateAiFeedback(QuizAttempt attempt) {
        if (attempt.isGeneratedFeedback()) return AiTextService.readable(attempt.getAiAssessment());
        List<String> missed = new ArrayList<>();
        for (StudentAnswer answer : getAnswers(attempt)) {
            if (!answer.isCorrect()) missed.add(answer.getQuestion().getQuestionText());
        }
        try {
            String feedback = feedbackService.generateAssessment(attempt, missed);
            if (feedback == null || feedback.isBlank()) throw new IllegalStateException("Gemini returned an empty response");
            attempt.setAiAssessment(feedback);
            attempt.setAnalysisSource("GEMINI");
        } catch (ResponseStatusException | IllegalStateException exception) {
            attempt.setAiAssessment(fallbackFeedback(attempt));
            attempt.setAnalysisSource("FALLBACK");
        }
        quizAttemptRepo.save(attempt);
        return AiTextService.readable(attempt.getAiAssessment());
    }
}
