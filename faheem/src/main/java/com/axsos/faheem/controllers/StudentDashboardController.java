package com.axsos.faheem.controllers;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.server.ResponseStatusException;

import com.axsos.faheem.models.Student;
import com.axsos.faheem.models.Subject;
import com.axsos.faheem.repositories.StudentRepository;
import com.axsos.faheem.repositories.StudentRepository.DashboardTopic;
import com.axsos.faheem.services.StudentPrincipal;

@Controller
public class StudentDashboardController {

	private final StudentRepository studentRepository;

	public StudentDashboardController(StudentRepository studentRepository) {
		this.studentRepository = studentRepository;
	}

	@GetMapping("/student/dashboard")
	public String dashboard(Authentication authentication, Model model) {
		Student student = studentRepository.findWithDashboardDetailsById(StudentPrincipal.idOf(authentication))
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student account not found"));
		List<DashboardTopic> topics = studentRepository.findDashboardTopics(student.getId());
		var measuredMastery = topics.stream().map(DashboardTopic::getMastery).filter(Objects::nonNull)
				.mapToInt(Integer::intValue).summaryStatistics();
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
		model.addAttribute("subjects", student.getAssignedSubjects().stream()
				.sorted(Comparator.comparing(Subject::getName, String.CASE_INSENSITIVE_ORDER))
				.toList());
		model.addAttribute("totalXp", student.getTotalXp());
		model.addAttribute("level", student.getLevel());
		model.addAttribute("xpThisLevel", student.getTotalXp() % 100);
		model.addAttribute("mastery", measuredMastery.getCount() == 0 ? null : Math.round(measuredMastery.getAverage()));
		model.addAttribute("measuredTopicCount", measuredMastery.getCount());
		model.addAttribute("subjectTopics", topics.stream().collect(Collectors.groupingBy(DashboardTopic::getSubjectId)));
		model.addAttribute("topicsToReview", topicsToReview);
		model.addAttribute("focusTopic", topicsToReview.isEmpty() ? null : topicsToReview.getFirst());
		model.addAttribute("recentQuizzes", studentRepository.findRecentQuizzes(student.getId(), PageRequest.of(0, 3)));
		return "student-dashboard";
	}
}
