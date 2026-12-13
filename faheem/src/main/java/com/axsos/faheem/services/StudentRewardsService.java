package com.axsos.faheem.services;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

import com.axsos.faheem.dto.Badge;
import com.axsos.faheem.models.Assessment;
import com.axsos.faheem.models.LearningPathItem;
import com.axsos.faheem.models.Question;
import com.axsos.faheem.models.QuestionReport;
import com.axsos.faheem.models.ShopItem;
import com.axsos.faheem.models.ShopPurchase;
import com.axsos.faheem.models.Teacher;
import com.axsos.faheem.models.Topic;
import com.axsos.faheem.models.Tutor;
import com.axsos.faheem.models.QuizAttempt;
import com.axsos.faheem.models.Student;
import com.axsos.faheem.models.StudentAnswer;
import com.axsos.faheem.repositories.PracticeActivityRepository;
import com.axsos.faheem.repositories.LearningPathRepository;
import com.axsos.faheem.repositories.QuestionReportRepository;
import com.axsos.faheem.repositories.QuizAttemptRepository;
import com.axsos.faheem.repositories.ShopPurchaseRepository;
import com.axsos.faheem.repositories.StudentRepository;

// The game side for students: badges, quests, the leaderboard, the daily
// streak, gold and the shop.
@Service
public class StudentRewardsService {
    public static final int CHEST_GOLD = 25;
    public static final int GOLD_PACK = 50;
    // The gold pack waits on this step of every learning path.
    public static final int GOLD_PACK_STEP = 3;

    private final QuizAttemptRepository attempts;
    private final StudentRepository students;
    private final StudentActivityService activity;
    private final PracticeActivityRepository practice;
    private final ShopPurchaseRepository purchases;
    private final QuestionReportRepository reports;
    private final LearningPathRepository paths;
    private final Clock clock;

    public StudentRewardsService(QuizAttemptRepository attempts, StudentRepository students,
            StudentActivityService activity, PracticeActivityRepository practice,
            ShopPurchaseRepository purchases, QuestionReportRepository reports,
            LearningPathRepository paths, Clock clock) {
        this.attempts = attempts;
        this.students = students;
        this.activity = activity;
        this.practice = practice;
        this.purchases = purchases;
        this.reports = reports;
        this.paths = paths;
        this.clock = clock;
    }

    public LocalDate today() {
        return LocalDate.now(clock);
    }

    // Counts today's visit for the daily streak. Called once per student page.
    @Transactional
    public void markSeen(Long studentId) {
        students.findById(studentId).ifPresent(student -> {
            if (student.markSeen(today())) students.save(student);
        });
    }

    // Opens today's chest once every quest is done. Gives gold once a day.
    @Transactional
    public boolean openChest(Long studentId) {
        Student student = locked(studentId);
        LocalDate today = today();
        boolean allDone = dailyQuests(studentId).stream().allMatch(Quest::done);
        if (!allDone || student.chestOpenedOn(today)) return false;
        student.openChest(today, CHEST_GOLD);
        return true;
    }

    // Collects the gold pack on step 3 of a learning path, once that step is done.
    @Transactional
    public boolean claimGoldPack(Long studentId, Long subjectId, Long itemId) {
        Student student = locked(studentId);
        LearningPathItem step = paths
                .findFirstByStudentIdAndSubjectIdAndAnalysisSourceOrderByCreatedAtDescIdDesc(studentId, subjectId, "TEACHER")
                .flatMap(path -> path.getItems().stream().filter(item -> item.getId().equals(itemId)).findFirst())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Learning path step not found."));
        if (step.getOrderNumber() != GOLD_PACK_STEP || !step.isCompleted() || step.isGoldClaimed()) return false;
        step.setGoldClaimed(true);
        student.setGold(student.getGold() + GOLD_PACK);
        return true;
    }

    // Spends gold on a shop item. A skin can only be bought once.
    @Transactional
    public String buy(Long studentId, ShopItem item) {
        Student student = locked(studentId);
        if (item.isSkin() && ownedSkins(studentId).contains(item)) return "You already own the " + item.getTitle() + ".";
        if (item.isSkin() && !unlockedTutors(student).contains(item.getTutor())) {
            return "Earn the " + item.getTutor().getUnlockBadge() + " badge to unlock " + item.getTutor().getTitle() + " first.";
        }
        if (student.getGold() < item.getCost()) {
            return "You need " + (item.getCost() - student.getGold()) + " more gold for the " + item.getTitle() + ".";
        }
        student.setGold(student.getGold() - item.getCost());
        purchases.save(new ShopPurchase(student, item, LocalDateTime.now(clock)));
        if (item.isSkin()) {
            student.setTutor(item.getTutor().name());
            student.setTutorSkin(item.name());
        }
        return null;
    }

    @Transactional(readOnly = true)
    public List<ShopPurchase> purchases(Long studentId) {
        return purchases.findByStudentIdOrderByBoughtAtDesc(studentId);
    }

    @Transactional(readOnly = true)
    public Set<ShopItem> ownedSkins(Long studentId) {
        Set<ShopItem> owned = new HashSet<>();
        for (ShopPurchase purchase : purchases.findByStudentIdOrderByBoughtAtDesc(studentId)) {
            ShopItem item = purchase.getShopItem();
            if (item != null && item.isSkin()) owned.add(item);
        }
        return owned;
    }

    // Wears a bought skin, or the classic tutor when skin is null.
    @Transactional
    public void wearSkin(Long studentId, ShopItem skin) {
        Student student = locked(studentId);
        if (skin != null && !ownedSkins(studentId).contains(skin)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Buy this skin in the shop first.");
        }
        student.setTutorSkin(skin == null ? null : skin.name());
        if (skin != null) student.setTutor(skin.getTutor().name());
    }

    // The tutors the student can chat with: the free ones, and each one
    // whose unlock badge the student has earned.
    @Transactional(readOnly = true)
    public Set<Tutor> unlockedTutors(Student student) {
        Set<String> earned = new HashSet<>();
        for (Badge badge : badges(student)) {
            if (badge.earned()) earned.add(badge.name());
        }
        Set<Tutor> unlocked = new HashSet<>();
        for (Tutor tutor : Tutor.values()) {
            if (tutor.getUnlockBadge() == null || earned.contains(tutor.getUnlockBadge())) unlocked.add(tutor);
        }
        return unlocked;
    }

    // What the tutor page shows: the tutor, the skin worn (null = everyday
    // look), the picture for that look, the unlocked tutors, and the bought
    // skins of this tutor.
    public record TutorLook(Tutor tutor, ShopItem skin, String image, Set<Tutor> unlocked, List<ShopItem> skins) {}

    @Transactional(readOnly = true)
    public TutorLook tutorLook(Long studentId) {
        Student student = students.findById(studentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student account not found."));
        Tutor tutor = Tutor.fromCode(student.getTutor());
        ShopItem skin = ShopItem.fromCode(student.getTutorSkin());
        if (skin != null && skin.getTutor() != tutor) skin = null;
        Set<ShopItem> owned = ownedSkins(studentId);
        List<ShopItem> skins = new ArrayList<>();
        for (ShopItem item : ShopItem.values()) {
            if (item.getTutor() == tutor && owned.contains(item)) skins.add(item);
        }
        return new TutorLook(tutor, skin, skin == null ? tutor.getImage() : skin.getImage(), unlockedTutors(student), skins);
    }

    // Switches to another unlocked tutor, in that tutor's everyday look
    // (a skin belongs to one tutor, so the old one comes off).
    @Transactional
    public void chooseTutor(Long studentId, Tutor tutor) {
        Student student = locked(studentId);
        if (!unlockedTutors(student).contains(tutor)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Earn the " + tutor.getUnlockBadge() + " badge to unlock " + tutor.getTitle() + ".");
        }
        ShopItem skin = ShopItem.fromCode(student.getTutorSkin());
        if (skin != null && skin.getTutor() != tutor) student.setTutorSkin(null);
        student.setTutor(tutor.name());
    }

    // Sends practice answers the student thinks are wrong to the teacher.
    @Transactional
    public int report(Long studentId, Topic topic, List<String[]> questions) {
        Student student = locked(studentId);
        for (String[] question : questions) {
            reports.save(new QuestionReport(student, topic, question[0], question[1], question[2], LocalDateTime.now(clock)));
        }
        return questions.size();
    }

    private Student locked(Long studentId) {
        return students.findLockedById(studentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student account not found."));
    }

    // Today's three quests. They reset every day because each one only
    // looks at what the student did today, using activity already saved.
    @Transactional(readOnly = true)
    public List<Quest> dailyQuests(Long studentId) {
        LocalDate today = LocalDate.now(clock);
        LocalDateTime start = today.atStartOfDay();
        LocalDateTime end = today.plusDays(1).atStartOfDay();
        List<Quest> quests = new ArrayList<>();
        quests.add(new Quest("⚡", "Answer today's daily challenge", "+10 XP if right",
                students.challengeDates(studentId).contains(today)));
        quests.add(new Quest("🎯", "Practise 1 question", "+5 XP per right answer",
                practice.existsByStudentIdAndCompletedAtBetween(studentId, start, end)));
        quests.add(new Quest("🏅", "Score 70% or more on an assessment", "Up to 50 XP",
                attempts.existsByStudentIdAndScoreGreaterThanEqualAndCompletedAtBetween(studentId, 70, start, end)));
        return quests;
    }

    public record Quest(String icon, String title, String reward, boolean done) {}

    // The reward a teacher of this student offers, or null when none set one.
    @Transactional(readOnly = true)
    public Teacher rewardTeacher(Long studentId) {
        Student me = students.findById(studentId).orElse(null);
        if (me == null) return null;
        for (Teacher teacher : me.getTeachers()) {
            if (teacher.getRewardPeriod() != null && teacher.getRewardName() != null) return teacher;
        }
        return null;
    }

    // Classroom leaderboard: everyone who shares a teacher with this student,
    // ranked by XP earned this week (or this month when monthly is true).
    // Returns the top 5, plus the student's own row when not in the top 5.
    @Transactional(readOnly = true)
    public List<LeaderboardRow> leaderboard(Student me, boolean monthly) {
        LocalDate today = today();
        List<Student> classmates = new ArrayList<>(students.findClassmates(me.getId()));
        boolean included = false;
        for (Student classmate : classmates) {
            if (classmate.getId().equals(me.getId())) included = true;
        }
        if (!included) classmates.add(me);
        java.util.function.ToIntFunction<Student> score = student -> monthly
                ? student.monthXpOn(today) : student.weekXpOn(today);
        classmates.sort(Comparator.comparingInt(score).reversed()
                .thenComparing(Student::getFirstName, String.CASE_INSENSITIVE_ORDER));
        List<LeaderboardRow> rows = new ArrayList<>();
        for (int i = 0; i < classmates.size(); i++) {
            Student student = classmates.get(i);
            boolean isMe = student.getId().equals(me.getId());
            if (i < 5 || isMe) {
                rows.add(new LeaderboardRow(i + 1, shortName(student), score.applyAsInt(student), student.getLevel(), isMe));
            }
        }
        return rows;
    }

    // First name and last initial, e.g. "Yousef A.", so the board is friendly
    // without showing full names to the whole class.
    private String shortName(Student student) {
        String last = student.getLastName() == null ? "" : student.getLastName().strip();
        return student.getFirstName() + (last.isEmpty() ? "" : " " + last.charAt(0) + ".");
    }

    public record LeaderboardRow(int rank, String name, int xp, int level, boolean me) {}

    // Every badge, earned or not, in the order they are usually earned.
    @Transactional(readOnly = true)
    public List<Badge> badges(Student student) {
        Long id = student.getId();
        List<QuizAttempt> taken = attempts.findByStudentId(id);
        int bestStreak = activity.longestStreak(id);
        int challenges = students.challengeDates(id).size();
        int bestScore = 0;
        for (QuizAttempt attempt : taken) {
            bestScore = Math.max(bestScore, attempt.getScore());
        }
        int quizzes = taken.size();
        int level = student.getLevel();

        List<Badge> all = new ArrayList<>();
        all.add(new Badge("📝", "First quiz", "Finish your first assessment",
                Math.min(quizzes, 1), 1, quizzes == 0 ? "No assessments yet" : "Done"));
        all.add(new Badge("📚", "Quiz regular", "Finish 5 assessments",
                Math.min(quizzes, 5), 5, Math.min(quizzes, 5) + " of 5 assessments"));
        all.add(new Badge("💯", "Perfect score", "Score 100% on an assessment",
                bestScore, 100, "Best score so far: " + bestScore + "%"));
        all.add(new Badge("🔥", "On fire", "Learn 3 days in a row",
                Math.min(bestStreak, 3), 3, Math.min(bestStreak, 3) + " of 3 days in a row"));
        all.add(new Badge("🏆", "Week warrior", "Learn 7 days in a row",
                Math.min(bestStreak, 7), 7, Math.min(bestStreak, 7) + " of 7 days in a row"));
        all.add(new Badge("🧩", "Challenge taker", "Answer 3 daily challenges",
                Math.min(challenges, 3), 3, Math.min(challenges, 3) + " of 3 challenges"));
        all.add(new Badge("⭐", "Level 5", "Reach level 5",
                Math.min(level, 5), 5, "Level " + Math.min(level, 5) + " of 5"));
        return all;
    }

    // The unearned badges closest to done, best first (the dashboard shows four).
    public List<Badge> nextBadges(List<Badge> all, int count) {
        List<Badge> open = new ArrayList<>();
        for (Badge badge : all) {
            if (!badge.earned()) open.add(badge);
        }
        open.sort((a, b) -> Integer.compare(b.percent(), a.percent()));
        return open.subList(0, Math.min(count, open.size()));
    }

    // Best score for each published assessment, keyed by assessment id.
    // An attempt does not store which assessment it came from, but a sitting
    // of an assessment uses that assessment's own questions, and a question
    // belongs to only one assessment. So an attempt whose questions all
    // belong to one assessment was a sitting of that assessment.
    // Attempts that match no assessment go in the subject's entry of
    // otherBestBySubject (the "Start subject assessment" button).
    @Transactional(readOnly = true)
    public BestScores bestScores(Long studentId, List<Assessment> tests) {
        Map<Long, Long> testOfQuestion = new HashMap<>();
        for (Assessment test : tests) {
            for (Question question : test.getQuestions()) testOfQuestion.put(question.getId(), test.getId());
        }
        Map<Long, Integer> byAssessment = new HashMap<>();
        Map<Long, Integer> otherBySubject = new HashMap<>();
        for (QuizAttempt attempt : attempts.findByStudentId(studentId)) {
            Set<Long> testIds = new HashSet<>();
            for (StudentAnswer answer : attempt.getAnswers()) {
                testIds.add(testOfQuestion.get(answer.getQuestion().getId()));
            }
            Map<Long, Integer> target = otherBySubject;
            Long key = attempt.getSubject().getId();
            if (testIds.size() == 1 && !testIds.contains(null)) {
                target = byAssessment;
                key = testIds.iterator().next();
            }
            target.merge(key, attempt.getScore(), Math::max);
        }
        return new BestScores(byAssessment, otherBySubject);
    }

    public record BestScores(Map<Long, Integer> byAssessment, Map<Long, Integer> otherBySubject) {}
}
