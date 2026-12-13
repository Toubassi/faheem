package com.axsos.faheem.services;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;

import com.axsos.faheem.dto.Badge;
import com.axsos.faheem.models.Student;
import com.axsos.faheem.models.Subject;
import com.axsos.faheem.repositories.StudentRepository;
import com.axsos.faheem.repositories.StudentRepository.DashboardTopic;



/*
 * Looks a student up by id. Controllers get the id from
 * StudentPrincipal.idOf(authentication), never from a request parameter,
 * so a student cannot ask for somebody else's record.
 *
 * NOTE: @Service was missing on this class when it was written. Without
 * it Spring never creates the bean and injection fails at startup.
 */
@Service
public class StudentService {

	private final StudentRepository studentRepo;
	
	private final SchoolYearProgress schoolYearProgress;
	private final StudentRewardsService rewards;

	public StudentService(StudentRepository studentRepo, SchoolYearProgress schoolYearProgress, StudentRewardsService rewards ) {
		this.studentRepo = studentRepo;
		this.schoolYearProgress = schoolYearProgress;
		this.rewards = rewards;
	}

	public Student findById(Long id) {
		return studentRepo.findById(id).orElse(null);
	}
	
	public void render(Student student, Integer schoolYear, Model model) {
		List<DashboardTopic> topics = studentRepo.findDashboardTopics(student.getId());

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

		var subjects = student.getAssignedSubjects().stream()
				.sorted(Comparator.comparing(Subject::getName, String.CASE_INSENSITIVE_ORDER))
				.toList();

		var subjectTopics = topics.stream().collect(Collectors.groupingBy(DashboardTopic::getSubjectId));

		model.addAttribute("firstName", student.getFirstName());
		model.addAttribute("subjects", subjects);
		model.addAttribute("schoolChart", schoolYearProgress.chart(student.getId(), subjects, schoolYear));
		model.addAttribute("totalXp", student.getTotalXp());
		model.addAttribute("level", student.getLevel());
		model.addAttribute("xpThisLevel", student.getTotalXp() % 100);

		// mastery is accuracy; curriculumProgress is how much has been attempted
		model.addAttribute("mastery", measuredMastery.getCount() == 0 ? null : Math.round(measuredMastery.getAverage()));
		model.addAttribute("measuredTopicCount", measuredMastery.getCount());
		model.addAttribute("curriculumTopicCount", topics.size());
		model.addAttribute("curriculumProgress",
				topics.isEmpty() ? 0 : Math.round(measuredMastery.getCount() * 100.0 / topics.size()));

		model.addAttribute("subjectTopics", subjectTopics);
		model.addAttribute("subjectCoverage", subjectTopics.entrySet().stream().collect(Collectors.toMap(
				Map.Entry::getKey,
				entry -> Math.round(entry.getValue().stream()
						.filter(topic -> topic.getMastery() != null).count() * 100.0 / entry.getValue().size()))));
		// Subject tiles: how many of a subject's topics the student has practised or been tested on.
		model.addAttribute("subjectDone", subjectTopics.entrySet().stream().collect(Collectors.toMap(
				Map.Entry::getKey,
				entry -> entry.getValue().stream().filter(topic -> topic.getMastery() != null).count())));

		model.addAttribute("topicsToReview", topicsToReview);
		model.addAttribute("focusTopic", topicsToReview.isEmpty() ? null : topicsToReview.getFirst());
		model.addAttribute("recentQuizzes", studentRepo.findRecentQuizzes(student.getId(), PageRequest.of(0, 3)));
		var badges = rewards.badges(student);
		model.addAttribute("badges", badges);
		model.addAttribute("earnedBadgeCount", badges.stream().filter(Badge::earned).count());
		model.addAttribute("nextBadges", rewards.nextBadges(badges, 4));
	}

}
