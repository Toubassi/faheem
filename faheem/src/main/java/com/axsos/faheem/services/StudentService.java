package com.axsos.faheem.services;

import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.axsos.faheem.dto.Badge;
import com.axsos.faheem.models.Student;
import com.axsos.faheem.models.StudentProgress;
import com.axsos.faheem.models.Subject;
import com.axsos.faheem.models.Theme;
import com.axsos.faheem.repositories.StudentProgressRepository;
import com.axsos.faheem.repositories.StudentRepository;
import com.axsos.faheem.repositories.StudentRepository.DashboardSubject;
import com.axsos.faheem.repositories.SubjectRepository;

/*
 * Everything a signed-in student sees about themselves: the dashboard, the
 * Subjects pages and the Leaderboards page.
 *
 * The page methods return a Map of "name -> value" for the JSP. The
 * controller only copies it into the Model (model.addAllAttributes), so the
 * rules stay here and the controller stays small.
 *
 * Student ids always come from StudentPrincipal.idOf(authentication), never
 * from a request parameter, so a student can only read their own record.
 */
@Service
public class StudentService {

	// the line between weak, growing and mastered - used by every page
	public static final int WEAK_BELOW = 50;
	public static final int MASTERED_FROM = 80;

	private final StudentRepository studentRepo;
	private final SubjectRepository subjectRepo;
	private final StudentProgressRepository studentProgressRepo;
	private final StudentRewardsService rewardsService;
	private final StudentActivityService activityService;
	private final LearningPathService learningPathService;

	public StudentService(StudentRepository studentRepo, SubjectRepository subjectRepo,
			StudentProgressRepository studentProgressRepo, StudentRewardsService rewardsService,
			StudentActivityService activityService, LearningPathService learningPathService) {
		this.studentRepo = studentRepo;
		this.subjectRepo = subjectRepo;
		this.studentProgressRepo = studentProgressRepo;
		this.rewardsService = rewardsService;
		this.activityService = activityService;
		this.learningPathService = learningPathService;
	}

	public Student find(Long id) {
		return studentRepo.findWithDashboardDetailsById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student account not found."));
	}

	// ---- dashboard ----

	@Transactional(readOnly = true)
	public Map<String, Object> dashboard(Long studentId, boolean showLevelCard) {
		Student student = find(studentId);
		Map<String, Object> page = new HashMap<>();
		List<DashboardSubject> measured = studentRepo.findDashboardSubjects(studentId);
		List<Subject> subjects = student.getAssignedSubjects().stream()
				.sorted(Comparator.comparing(Subject::getName, String.CASE_INSENSITIVE_ORDER)).toList();

		// subject id -> 1 when the student has started it (practice or assessment), else 0
		Map<Long, Integer> subjectDone = new HashMap<>();
		DashboardSubject focus = null;
		for (DashboardSubject row : measured) {
			subjectDone.put(row.getSubjectId(), row.getMastery() == null ? 0 : 1);
			if (row.getMastery() != null && row.getMastery() < 75
					&& (focus == null || row.getMastery() < focus.getMastery())) {
				focus = row;
			}
		}
		page.put("showLevelCard", showLevelCard);
		page.put("firstName", student.getFirstName());
		page.put("subjects", subjects);
		page.put("subjectDone", subjectDone);
		page.put("focusSubject", focus);
		page.put("totalXp", student.getTotalXp());
		page.put("level", student.getLevel());
		page.put("xpThisLevel", student.getTotalXp() % 100);
		page.put("upNext", learningPathService.upNext(studentId));
		page.put("streak", activityService.streak(studentId));
		page.put("challengeAnswered", student.dailyChallengeResult(rewardsService.today()) != null);
		page.put("chestOpened", student.chestOpenedOn(rewardsService.today()));
		page.put("chestGold", StudentRewardsService.CHEST_GOLD);
		page.put("week", activityService.thisWeek(studentId));
		page.put("levelTitle", student.getLevelTitle());
		var quests = rewardsService.dailyQuests(studentId);
		page.put("quests", quests);
		page.put("questsDone", quests.stream().filter(StudentRewardsService.Quest::done).count());
		page.put("xpToNextLevel", 100 - student.getTotalXp() % 100);
		String first = student.getFirstName() == null ? "" : student.getFirstName().strip();
		page.put("initial", first.isEmpty() ? "?" : first.substring(0, 1).toUpperCase());
		List<Badge> badges = rewardsService.badges(student);
		page.put("badges", badges);
		page.put("earnedBadgeCount", badges.stream().filter(Badge::earned).count());
		page.put("nextBadges", rewardsService.nextBadges(badges, 4));
		return page;
	}

	// ---- leaderboards ----

	@Transactional(readOnly = true)
	public Map<String, Object> leaderboards(Long studentId) {
		Student student = find(studentId);
		var rewardTeacher = rewardsService.rewardTeacher(studentId);
		boolean monthly = rewardTeacher != null && "MONTHLY".equals(rewardTeacher.getRewardPeriod());
		Map<String, Object> page = new HashMap<>();
		page.put("reward", rewardTeacher);
		page.put("monthly", monthly);
		page.put("leaderboard", rewardsService.leaderboard(student, monthly));
		List<Badge> badges = rewardsService.badges(student);
		page.put("badges", badges);
		page.put("earnedBadgeCount", badges.stream().filter(Badge::earned).count());
		return page;
	}

	// ---- subjects ----

	// subject id -> mastery 0-100 (0 when never measured)
	public Map<Long, Integer> masteryBySubject(Long studentId) {
		Map<Long, Integer> mastery = new HashMap<>();
		for (StudentProgress progress : studentProgressRepo.findByStudentId(studentId)) {
			mastery.put(progress.getSubject().getId(), progress.getMasteryPercentage());
		}
		return mastery;
	}

	public Map<String, Object> subjects(Long studentId) {
		Map<String, Object> page = new LinkedHashMap<>();
		List<Subject> subjects = subjectRepo.findByStudentsIdOrderByNameAsc(studentId);
		Map<Long, Integer> mastery = masteryBySubject(studentId);
		Map<Long, Integer> masteryBySubject = new HashMap<>();
		for (Subject subject : subjects) masteryBySubject.put(subject.getId(), mastery.getOrDefault(subject.getId(), 0));
		page.put("student", find(studentId));
		page.put("subjects", subjects);
		page.put("masteryBySubject", masteryBySubject);
		page.put("weakBelow", WEAK_BELOW);
		page.put("masteredFrom", MASTERED_FROM);
		return page;
	}

	// One assigned subject, or 404 - a student cannot open a subject that is not theirs.
	public Subject assignedSubject(Long studentId, Long subjectId) {
		return subjectRepo.findDistinctByIdAndStudentsId(subjectId, studentId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Subject not found."));
	}

	public Map<String, Object> subjectDetails(Long studentId, Long subjectId) {
		Subject subject = assignedSubject(studentId, subjectId);
		var progress = studentProgressRepo.findByStudentIdAndSubjectId(studentId, subjectId).orElse(null);
		Map<String, Object> page = new LinkedHashMap<>();
		page.put("student", find(studentId));
		page.put("subject", subject);
		page.put("overallMastery", progress == null ? 0 : progress.getMasteryPercentage());
		page.put("activityCount", progress == null ? 0 : progress.getCompletedActivities());
		page.put("weakBelow", WEAK_BELOW);
		page.put("masteredFrom", MASTERED_FROM);
		return page;
	}

	// ---- theme ----

	@Transactional
	public void setTheme(Long studentId, String theme) {
		find(studentId).setTheme(Theme.fromId(theme).getId());
	}
}
