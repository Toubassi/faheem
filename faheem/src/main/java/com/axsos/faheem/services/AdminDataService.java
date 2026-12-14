package com.axsos.faheem.services;

import java.util.List;

import jakarta.persistence.EntityManager;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AdminDataService {
    public static final int PAGE_SIZE = 50;
    private final EntityManager entities;

    public AdminDataService(EntityManager entities) {
        this.entities = entities;
    }

    public List<Object[]> rows(Dataset dataset, int page) {
        return entities.createQuery(dataset.query, Object[].class)
                .setFirstResult(page * PAGE_SIZE).setMaxResults(PAGE_SIZE + 1).getResultList();
    }

    public Overview overview() {
        return new Overview(count("select count(r) from Teacher r"), count("select count(r) from Student r"),
                count("select count(r) from Assessment r"),
                count("select count(r) from QuestionReport r where r.resolved = false"),
                count("select coalesce(sum(r.cost), 0L) from ShopPurchase r"));
    }

    private long count(String query) {
        return entities.createQuery(query, Long.class).getSingleResult();
    }

    public record Overview(long teachers, long students, long assessments, long openReports, long goldSpent) {}

    // List only fields intended for administration. Credentials and submission tokens stay out of every query.
    public enum Dataset {
        TEACHERS("Teachers", "Teacher", "id desc", "id, firstName, lastName, email, createdAt", "ID|First name|Last name|Email|Created"),
        STUDENTS("Students", "Student", "id desc", "id, firstName, lastName, username, totalXp, gold, createdAt", "ID|First name|Last name|Username|XP|Gold|Created"),
        ROSTERS("Teacher rosters", "select r.id, student.id from Teacher r join r.students student order by r.id, student.id", "Teacher ID|Student ID"),
        SUBJECTS("Subjects", "Subject", "id desc", "id, name, displayName, description, teacher.id", "ID|Name|Display name|Description|Teacher ID"),
        ASSIGNMENTS("Subject assignments", "select r.id, subject.id from Student r join r.assignedSubjects subject order by r.id, subject.id", "Student ID|Subject ID"),
        CURRICULUM("Curriculum files", "CurriculumFile", "id desc", "id, subject.id, mediaType", "ID|Subject ID|Media type"),
        ASSESSMENTS("Assessments", "Assessment", "id desc", "id, subject.id, title, published, aiGenerated, curriculumSummary", "ID|Subject ID|Title|Published|AI generated|Curriculum summary"),
        ASSESSMENT_QUESTIONS("Assessment question links", "select r.id, question.id from Assessment r join r.questions question order by r.id, question.id", "Assessment ID|Question ID"),
        QUESTIONS("Questions", "Question", "id desc", "id, subject.id, teacher.id, questionText, optionA, optionB, optionC, optionD, correctAnswer, explanation, source", "ID|Subject ID|Teacher ID|Question|A|B|C|D|Correct answer|Explanation|Source"),
        ATTEMPTS("Assessment attempts", "QuizAttempt", "id desc", "id, student.id, subject.id, score, totalQuestions, correctAnswers, xpEarned, completedAt, aiAssessment", "ID|Student ID|Subject ID|Score|Questions|Correct|XP|Completed|Feedback"),
        ANSWERS("Assessment answers", "StudentAnswer", "id desc", "id, quizAttempt.id, question.id, selectedAnswer, correct", "ID|Attempt ID|Question ID|Answer|Correct"),
        PROGRESS("Student progress", "StudentProgress", "id desc", "id, student.id, subject.id, masteryPercentage, completedActivities", "ID|Student ID|Subject ID|Mastery (%)|Activities"),
        PRACTICE("Practice activity", "PracticeActivity", "id desc", "id, student.id, completedAt", "ID|Student ID|Completed"),
        PATHS("Learning paths", "LearningPath", "id desc", "id, student.id, teacher.id, aiSummary, createdAt", "ID|Student ID|Teacher ID|Summary|Created"),
        PATH_STEPS("Learning path steps", "LearningPathItem", "id desc", "id, learningPath.id, subject.id, orderNumber, recommendation, completed", "ID|Path ID|Subject ID|Order|Recommendation|Completed"),
        TUTOR("Tutor history", "TutorTurn", "id desc", "id, student.id, subject.id, prompt, reply, createdAt", "ID|Student ID|Subject ID|Prompt|Reply|Created"),
        TRIVIA("Daily challenges", "DailyTriviaQuestion", "challengeDate desc", "challengeDate, prompt, choiceA, choiceB, choiceC, choiceD, correctIndex", "Date|Prompt|A|B|C|D|Correct index (0–3)"),
        REPORTS("Question reports", "QuestionReport", "resolved asc, r.id desc", "id, student.id, subject.id, questionText, studentAnswer, correctAnswer, createdAt, resolved", "ID|Student ID|Subject ID|Question|Student answer|Correct answer|Created|Resolved"),
        SHOP("Gold redemptions", "ShopPurchase", "id desc", "id, student.id, item, cost, done, boughtAt", "ID|Student ID|Item|Gold spent|Fulfilled|Redeemed"),
        CASH("Cash transactions", "CashTransaction", "transactionDate desc, r.id desc", "transactionDate, currencyCode, amount, note", "Date|Currency|Signed amount|Note");

        private final String title;
        private final String query;
        private final List<String> headings;

        Dataset(String title, String entity, String order, String fields, String headings) {
            this(title, "select r." + fields.replace(", ", ", r.") + " from " + entity + " r order by r." + order,
                    headings);
        }

        Dataset(String title, String query, String headings) {
            this.title = title;
            this.query = query;
            this.headings = List.of(headings.split("\\|"));
        }

        public String getTitle() { return title; }
        public List<String> getHeadings() { return headings; }
    }
}
