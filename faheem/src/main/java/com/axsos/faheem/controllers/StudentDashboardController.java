package com.axsos.faheem.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.axsos.faheem.models.Student;
import com.axsos.faheem.repositories.StudentRepository;
import com.axsos.faheem.repositories.TeacherRepository;
import com.axsos.faheem.services.DailyChallengeService;

import com.axsos.faheem.services.StudentActivityService;
import com.axsos.faheem.services.StudentLearningPathService;
import com.axsos.faheem.services.StudentPrincipal;
import com.axsos.faheem.services.StudentRewardsService;
import com.axsos.faheem.services.StudentService;

import jakarta.servlet.http.HttpSession;

@Controller
public class StudentDashboardController {

	private final StudentRepository studentRepository;
	private final StudentService studentService;
	private final TeacherRepository teachers;
	private final StudentActivityService activity;
	private final DailyChallengeService challenges;
	private final StudentRewardsService rewards;
	private final StudentLearningPathService learningPaths;

	public StudentDashboardController(StudentRepository studentRepository, StudentService studentService,
			TeacherRepository teachers, StudentActivityService activity, DailyChallengeService challenges,
			StudentRewardsService rewards, StudentLearningPathService learningPaths) {
		this.studentRepository = studentRepository;
		this.studentService = studentService;
		this.teachers = teachers;
		this.activity = activity;
		this.challenges = challenges;
		this.rewards = rewards;
		this.learningPaths = learningPaths;
	}

	@GetMapping("/student/dashboard/daily-challenge")
	@ResponseBody
	public DailyChallengeService.Challenge dailyChallenge(Authentication authentication) {
		return challenges.today(StudentPrincipal.idOf(authentication));
	}

	@PostMapping("/student/dashboard/daily-challenge")
	@ResponseBody
	public DailyChallengeService.Challenge answerDailyChallenge(Authentication authentication,
			@RequestParam String date, @RequestParam int choice) {
		return challenges.answer(StudentPrincipal.idOf(authentication), date, choice);
	}

	@GetMapping("/student/dashboard")
	public String dashboard(Authentication authentication,
	                        @RequestParam(required = false) Integer schoolYear,
	                        HttpSession session, Model model) {
		Student student = findStudent(StudentPrincipal.idOf(authentication));
		// The Level / XP card shows once per sign-in. Signing out ends the
		// session, so it comes back on the next sign-in.
		model.addAttribute("showLevelCard", session.getAttribute("levelCardShown") == null);
		session.setAttribute("levelCardShown", true);
		studentService.render(student, schoolYear, model);
		// Student-only cards: the "Up next" step and the streak on the player card.
		model.addAttribute("upNext", learningPaths.upNext(student.getId()));
		model.addAttribute("streak", student.streakOn(rewards.today()));
		// The challenge card is only shown until today's question is answered.
		model.addAttribute("challengeAnswered", student.dailyChallengeResult(rewards.today()) != null);
		model.addAttribute("chestOpened", student.chestOpenedOn(rewards.today()));
		model.addAttribute("chestGold", StudentRewardsService.CHEST_GOLD);
		model.addAttribute("week", activity.thisWeek(student.getId()));
		model.addAttribute("levelTitle", student.getLevelTitle());
		var quests = rewards.dailyQuests(student.getId());
		model.addAttribute("quests", quests);
		model.addAttribute("questsDone", quests.stream().filter(StudentRewardsService.Quest::done).count());
		model.addAttribute("xpToNextLevel", 100 - student.getTotalXp() % 100);
		String first = student.getFirstName() == null ? "" : student.getFirstName().strip();
		model.addAttribute("initial", first.isEmpty() ? "?" : first.substring(0, 1).toUpperCase());
		return "student-dashboard";
	}

	// Opens today's quest chest for gold, once every quest is done.
	@PostMapping("/student/dashboard/chest")
	public String openChest(Authentication authentication, RedirectAttributes redirect) {
		boolean opened = rewards.openChest(StudentPrincipal.idOf(authentication));
		redirect.addFlashAttribute("chestStatus", opened
				? "You opened the chest and found " + StudentRewardsService.CHEST_GOLD + " gold!"
				: "Finish all of today's quests to open the chest.");
		if (opened) redirect.addFlashAttribute("goldPop", StudentRewardsService.CHEST_GOLD);
		return "redirect:/student/dashboard#quests";
	}

	// Leaderboards: the classroom board for the teacher's reward period, the
	// reward itself and the student's badges. It replaces My Progress; the
	// teacher still sees the full stats on the student's progress page.
	@GetMapping("/student/leaderboards")
	public String leaderboards(Authentication authentication, Model model) {
		Student student = findStudent(StudentPrincipal.idOf(authentication));
		var rewardTeacher = rewards.rewardTeacher(student.getId());
		boolean monthly = rewardTeacher != null && "MONTHLY".equals(rewardTeacher.getRewardPeriod());
		model.addAttribute("reward", rewardTeacher);
		model.addAttribute("monthly", monthly);
		model.addAttribute("leaderboard", rewards.leaderboard(student, monthly));
		var badges = rewards.badges(student);
		model.addAttribute("badges", badges);
		model.addAttribute("earnedBadgeCount", badges.stream().filter(com.axsos.faheem.dto.Badge::earned).count());
		return "student-leaderboards";
	}

	// Old bookmarks of My Progress land on Leaderboards.
	@GetMapping("/student/progress")
	public String progress() {
		return "redirect:/student/leaderboards";
	}

	// Only teachers linked to the student can open their progress.
	@GetMapping("/teacher/students/{id}/dashboard")
	public String teacherPreview(@PathVariable Long id, Authentication authentication,
			@RequestParam(required = false) Integer schoolYear, Model model) {
		var teacher = teachers.findByEmail(authentication.getName())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Teacher account not found."));
		Student student = studentRepository.findWithSubjectsByIdAndTeachersId(id, teacher.getId())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student account not found."));
		model.addAttribute("teacherPreview", true);
		model.addAttribute("progressPath", "/teacher/students/" + id + "/dashboard");
		model.addAttribute("previewStudentId", id);
		// The teacher menu is shown here, so the student navbar's XP, level
		// and streak values are not needed.
		studentService.render(student, schoolYear, model);
		// The teacher's read-only view keeps the full stats layout.
		return "teacher-student-progress";
	}

	private Student findStudent(Long id) {
		return studentRepository.findWithDashboardDetailsById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student account not found."));
	}

	// Both views show the same real numbers.
	
}
