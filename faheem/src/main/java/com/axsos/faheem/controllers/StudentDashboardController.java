package com.axsos.faheem.controllers;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.data.domain.PageRequest;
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

import com.axsos.faheem.models.Student;
import com.axsos.faheem.models.Subject;
import com.axsos.faheem.repositories.StudentRepository;
import com.axsos.faheem.repositories.TeacherRepository;
import com.axsos.faheem.repositories.StudentRepository.DashboardTopic;
import com.axsos.faheem.services.DailyChallengeService;
import com.axsos.faheem.services.SchoolYearProgress;
import com.axsos.faheem.services.StudentActivityService;
import com.axsos.faheem.services.StudentPrincipal;
import com.axsos.faheem.services.SchoolYearProgress;
import com.axsos.faheem.services.StudentActivityService;

@Controller
public class StudentDashboardController {

	private final StudentRepository studentRepository;
	private final SchoolYearProgress schoolYearProgress;
	private final TeacherRepository teachers;
	private final StudentActivityService activity;
	private final DailyChallengeService challenges;

	public StudentDashboardController(StudentRepository studentRepository, SchoolYearProgress schoolYearProgress,
			TeacherRepository teachers, StudentActivityService activity, DailyChallengeService challenges) {
		this.studentRepository = studentRepository;
		this.schoolYearProgress = schoolYearProgress;
		this.teachers = teachers;
		this.activity = activity;
		this.challenges = challenges;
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
	public String dashboard(Authentication authentication, @RequestParam(required = false) Integer schoolYear, Model model) {
		Student student = studentRepository.findWithSubjectsById(StudentPrincipal.idOf(authentication))
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student account not found"));
		model.addAttribute("dashboardPath", "/student/dashboard");
		return render(student, schoolYear, model);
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
		model.addAttribute("dashboardPath", "/teacher/students/" + id + "/dashboard");
		model.addAttribute("previewStudentId", id);
		model.addAttribute("navXp", student.getTotalXp());
		model.addAttribute("navLevel", student.getLevel());
		model.addAttribute("navStreak", activity.streak(id));
		return render(student, schoolYear, model);
	}

	// Both views use the same real numbers, including coverage across assigned curriculum topics.
	private String render(Student student, Integer schoolYear, Model model) {
		List<DashboardTopic> topics = studentRepository.findDashboardTopics(student.getId());

		var measuredMastery = topics.stream()
				.map(DashboardTopic::getMastery)
				.filter(Objects::nonNull)
				.mapToInt(Integer::intValue)
				.summaryStatistics();

		List<DashboardTopic> topicsToReview = topics.stream()
				.filter(topic -> topic.getMastery() != null && topic.getMastery() < 75)
				.sorted(Comparator.comparingInt(DashboardTopic::getMastery))
				.limit(3)
				.toList();

		model.addAttribute("firstName", student.getFirstName());
		/*
		 * teacherName is gone on purpose. A student can now have several
		 * teachers, and the student has no say over who they are, so
		 * naming one on their dashboard is both wrong and pointless.
		 */
		var subjects = student.getAssignedSubjects().stream()
				.sorted(Comparator.comparing(Subject::getName, String.CASE_INSENSITIVE_ORDER))
				.toList();
		model.addAttribute("subjects", subjects);
		model.addAttribute("schoolChart", schoolYearProgress.chart(student.getId(), subjects, schoolYear));
		model.addAttribute("totalXp", student.getTotalXp());
		model.addAttribute("level", student.getLevel());
		model.addAttribute("xpThisLevel", student.getTotalXp() % 100);

		// mastery is accuracy; curriculumProgress is how much has been attempted
		model.addAttribute("mastery", measuredMastery.getCount() == 0 ? null : Math.round(measuredMastery.getAverage()));
		model.addAttribute("measuredTopicCount", measuredMastery.getCount());
		model.addAttribute("curriculumTopicCount", topics.size());
		model.addAttribute("curriculumProgress", topics.isEmpty() ? 0 : Math.round(measuredMastery.getCount() * 100.0 / topics.size()));
		// Keep the progress percentage separate from the accuracy (mastery) percentage.
		var subjectTopics = topics.stream().collect(Collectors.groupingBy(DashboardTopic::getSubjectId));
		model.addAttribute("subjectTopics", subjectTopics);
		model.addAttribute("subjectCoverage", subjectTopics.entrySet().stream().collect(Collectors.toMap(
				java.util.Map.Entry::getKey, entry -> Math.round(entry.getValue().stream()
						.filter(topic -> topic.getMastery() != null).count() * 100.0 / entry.getValue().size()))));
		model.addAttribute("topicsToReview", topicsToReview);
		model.addAttribute("focusTopic", topicsToReview.isEmpty() ? null : topicsToReview.getFirst());
		model.addAttribute("recentQuizzes", studentRepository.findRecentQuizzes(student.getId(), PageRequest.of(0, 3)));
		return "student-dashboard";
	}
}
