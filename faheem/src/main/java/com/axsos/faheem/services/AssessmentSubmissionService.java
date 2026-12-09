package com.axsos.faheem.services;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.axsos.faheem.models.Question;
import com.axsos.faheem.models.QuizAttempt;
import com.axsos.faheem.models.Student;
import com.axsos.faheem.models.StudentAnswer;
import com.axsos.faheem.models.Subject;
import com.axsos.faheem.repositories.QuestionRepository;
import com.axsos.faheem.repositories.QuizAttemptRepository;
import com.axsos.faheem.repositories.StudentRepository;

// NOTE: must be Spring's Transactional, not jakarta.transaction's.
// Only this one has the readOnly attribute used below.
import org.springframework.transaction.annotation.Transactional;

@Service
public class AssessmentSubmissionService {
	
    private final QuestionRepository questionRepo;
    private final QuizAttemptRepository quizAttemptRepo;
    private final StudentRepository studentRepo;

    public AssessmentSubmissionService(
            QuestionRepository questionRepo,
            QuizAttemptRepository quizAttemptRepo,
            StudentRepository studentRepo) {

        this.questionRepo = questionRepo;
        this.quizAttemptRepo = quizAttemptRepo;
        this.studentRepo = studentRepo;
    }


    // Find a subject assigned to the student
    private Subject findAssignedSubject(
            Student student, Long subjectId) {

        for (Subject subject : student.getAssignedSubjects()) {

            if (subject.getId().equals(subjectId)) {
                return subject;
            }
        }

        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "This subject is not assigned to you");
    }


    // Retrieve the student's assigned subjects
    @Transactional(readOnly = true)
    public List<Subject> getAssignedSubjects(String username) {

        Student student = studentRepo
                .findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student not found"));

        return new ArrayList<>(student.getAssignedSubjects());
    }


    // Retrieve questions when starting an assessment
    @Transactional(readOnly = true)
    public List<Question> getAssessmentQuestions(
            Long subjectId, String username) {

        Student student = studentRepo
                .findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student not found"));

        findAssignedSubject(student, subjectId);

        List<Question> questions =
                questionRepo.findByTopicSubjectIdOrderByIdAsc(
                        subjectId);

        if (questions.isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "This subject has no questions");
        }

        return questions;
    }


    // Find an assessment that was already submitted
    public QuizAttempt findExistingAttempt(
            String token, String username) {

        return quizAttemptRepo
                .findBySubmissionTokenAndStudentUsername(
                        token, username)
                .orElse(null);
    }


    // Grade and save the assessment
    @Transactional
    public QuizAttempt submitAssessment(
            Long subjectId,
            String username,
            String submissionToken,
            List<Long> questionIds,
            Map<String, String> submittedAnswers) {

        // 1. Find and lock the student
        Student student = studentRepo
                .findByUsernameForUpdate(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student not found"));


        // 2. Prevent duplicate submissions
        QuizAttempt existingAttempt =
                findExistingAttempt(submissionToken, username);

        if (existingAttempt != null) {

            if (!existingAttempt.getSubject()
                    .getId().equals(subjectId)) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid assessment subject");
            }

            return existingAttempt;
        }


        // 3. Verify the student can access the subject
        Subject subject =
                findAssignedSubject(student, subjectId);


        // 4. Retrieve the original assessment questions
        List<Question> questions = new ArrayList<>();

        for (Long questionId : questionIds) {

            Question question = questionRepo
                    .findById(questionId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Question no longer exists"));

            if (!question.getTopic().getSubject()
                    .getId().equals(subjectId)) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid assessment question");
            }

            questions.add(question);
        }

        if (questions.isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Assessment has no questions");
        }


        // 5. Create the quiz attempt
        QuizAttempt attempt = new QuizAttempt();

        attempt.setStudent(student);
        attempt.setSubject(subject);
        attempt.setSubmissionToken(submissionToken);

        int totalQuestions = questions.size();
        int correctAnswers = 0;

        List<StudentAnswer> answers = new ArrayList<>();


        // 6. Grade every question
        for (Question question : questions) {

            String selectedAnswer = submittedAnswers.get(
                    "answer_" + question.getId());


            // Validate the submitted answer
            if (selectedAnswer == null
                    || !selectedAnswer.matches("[ABCD]")) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Please answer every question");
            }


            // Compare with the correct answer from MySQL
            boolean correct = question.getCorrectAnswer()
                    .equals(selectedAnswer);

            if (correct) {
                correctAnswers++;
            }


            // Create the StudentAnswer
            StudentAnswer answer = new StudentAnswer();

            answer.setQuestion(question);
            answer.setQuizAttempt(attempt);
            answer.setSelectedAnswer(selectedAnswer);
            answer.setCorrect(correct);

            answers.add(answer);
        }


        // 7. Calculate the score
        int score = (int) Math.round(
                correctAnswers * 100.0 / totalQuestions);


        // 8. Calculate the XP earned
        int xpEarned = correctAnswers * 5;


        // 9. Complete the quiz attempt
        attempt.setScore(score);
        attempt.setTotalQuestions(totalQuestions);
        attempt.setCorrectAnswers(correctAnswers);
        attempt.setXpEarned(xpEarned);
        attempt.setCompletedAt(LocalDateTime.now());
        attempt.setAnswers(answers);


        // 10. Update the student's total XP
        student.setTotalXp(
                student.getTotalXp() + xpEarned);


        // 11. Save the attempt and its answers
        QuizAttempt savedAttempt =
                quizAttemptRepo.save(attempt);


        // 12. Save the updated student
        studentRepo.save(student);


        // 13. Return the completed assessment
        return savedAttempt;
    }

}
