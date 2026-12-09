package com.axsos.faheem.services;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.axsos.faheem.dto.TopicPerformance;
import com.axsos.faheem.models.QuizAttempt;
import com.axsos.faheem.models.StudentAnswer;
import com.axsos.faheem.models.Topic;

@Service
public class AssessmentResultService {
	private final QuizAttemptService quizAttemptService;
    private final StudentAnswerService studentAnswerService;
    private final GeminiService geminiService;

    public AssessmentResultService(
            QuizAttemptService quizAttemptService,
            StudentAnswerService studentAnswerService,
            GeminiService geminiService) {

        this.quizAttemptService = quizAttemptService;
        this.studentAnswerService = studentAnswerService;
        this.geminiService = geminiService;
    }
    
 // Retrieve the student's assessment
    public QuizAttempt getResult(Long id, String username) {

        return quizAttemptService
                .findStudentAttempt(id, username);
    }

    // Retrieve the assessment answers
    public List<StudentAnswer> getAnswers(
            QuizAttempt attempt) {

        return studentAnswerService
                .findAttemptAnswers(attempt.getId());
    }

    // Calculate performance by topic
    public List<TopicPerformance> getTopicPerformance(
            List<StudentAnswer> answers) {

        List<TopicPerformance> performances =
                new ArrayList<>();

        for (StudentAnswer answer : answers) {

            Topic topic = answer.getQuestion().getTopic();

            TopicPerformance performance = null;

            // Check if the topic already exists in the list
            for (TopicPerformance item : performances) {

                if (item.getTopicId().equals(topic.getId())) {

                    performance = item;
                    break;
                }
            }

            // If the topic does not exist, create it
            if (performance == null) {

                performance = new TopicPerformance(
                        topic.getId(),
                        topic.getName());

                performances.add(performance);
            }

            // Count the answer
            performance.addAnswer(answer.isCorrect());
        }

        return performances;
    }

    // Generate feedback without AI if Gemini is unavailable
    public String generateFallbackAssessment(
            List<TopicPerformance> performances) {

        if (performances.isEmpty()) {
            return "There are no answers available to analyze.";
        }

        String feedback = "Your assessment is complete. ";

        for (TopicPerformance topic : performances) {

            if (topic.getPercentage() >= 80) {

                feedback += "You performed well in "
                        + topic.getTopicName() + ". ";

            } else if (topic.getPercentage() >= 60) {

                feedback += "You are making progress in "
                        + topic.getTopicName()
                        + ", but more practice would help. ";

            } else {

                feedback += "We recommend focusing on "
                        + topic.getTopicName() + ". ";
            }
        }

        return feedback;
    }
    
    public String generateAiAssessment(
            QuizAttempt attempt,
            List<TopicPerformance> performances) {

        // If Gemini feedback already exists, return it
        if ("GEMINI".equals(attempt.getAnalysisSource())
                && attempt.getAiAssessment() != null
                && !attempt.getAiAssessment().isBlank()) {

            return attempt.getAiAssessment();
        }

        // Do not send an empty assessment to Gemini
        if (performances.isEmpty()) {

            return generateFallbackAssessment(performances);
        }

        try {

            String feedback = geminiService.generateAssessment(
                    attempt, performances);

            if (feedback == null || feedback.isBlank()) {

                throw new IllegalStateException(
                        "Gemini returned an empty response");
            }

            attempt.setAiAssessment(feedback);
            attempt.setAnalysisSource("GEMINI");

        } catch (Exception e) {

            String feedback =
                    generateFallbackAssessment(performances);

            attempt.setAiAssessment(feedback);
            attempt.setAnalysisSource("FALLBACK");
        }

        quizAttemptService.saveAttempt(attempt);

        return attempt.getAiAssessment();
    }
    
}
