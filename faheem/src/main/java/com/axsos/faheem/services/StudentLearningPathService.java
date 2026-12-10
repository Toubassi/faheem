package com.axsos.faheem.services;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.axsos.faheem.models.LearningPath;
import com.axsos.faheem.models.LearningPathItem;
import com.axsos.faheem.models.Student;
import com.axsos.faheem.models.Subject;
import com.axsos.faheem.models.Topic;
import com.axsos.faheem.repositories.LearningPathRepository;
import com.axsos.faheem.repositories.StudentRepository;
import com.axsos.faheem.repositories.StudentRepository.DashboardTopic;

@Service
public class StudentLearningPathService {
	private static final int REVIEW_MASTERY = 75;
	private final StudentRepository students;
	private final LearningPathRepository paths;

	public StudentLearningPathService(StudentRepository students, LearningPathRepository paths) {
		this.students = students;
		this.paths = paths;
	}

	@Transactional(readOnly = true)
	public Overview overview(Long studentId, Long subjectId) {
		Student student = students.findWithDashboardDetailsById(studentId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student account not found."));
		List<Subject> subjects = student.getAssignedSubjects().stream()
				.sorted(Comparator.comparing(Subject::getName, String.CASE_INSENSITIVE_ORDER)).toList();
		Subject subject = subjectId == null ? subjects.stream().findFirst().orElse(null) : assignedSubject(student, subjectId);
		if (subject == null) {
			return new Overview(student, subjects, null, null, false);
		}
		LearningPath path = paths.findFirstByStudentIdAndSubjectIdOrderByCreatedAtDescIdDesc(studentId, subject.getId())
				.orElse(null);
		boolean canCreate = (path == null || path.getItems().isEmpty()) && !subject.getTopics().isEmpty();
		return new Overview(student, subjects, subject, path, canCreate);
	}

	@Transactional
	public boolean create(Long studentId, Long subjectId) {
		Student student = lockStudent(studentId);
		Subject subject = assignedSubject(student, subjectId);
		var existingPath = paths.findFirstByStudentIdAndSubjectIdOrderByCreatedAtDescIdDesc(studentId, subjectId);
		if (existingPath.filter(path -> !path.getItems().isEmpty()).isPresent() || subject.getTopics().isEmpty()) {
			return false;
		}
		Map<Long, Integer> mastery = students.findDashboardTopics(studentId).stream()
				.filter(topic -> subjectId.equals(topic.getSubjectId()) && topic.getMastery() != null)
				.collect(Collectors.toMap(DashboardTopic::getTopicId, DashboardTopic::getMastery));
		List<Topic> topics = subject.getTopics().stream()
				.sorted(Comparator.comparingInt((Topic topic) -> mastery.getOrDefault(topic.getId(), REVIEW_MASTERY))
						.thenComparing(Topic::getDifficulty)
						.thenComparing(Topic::getName, String.CASE_INSENSITIVE_ORDER)
						.thenComparing(Topic::getId))
				.toList();

		LearningPath path = existingPath.orElseGet(LearningPath::new);
		path.setStudent(student);
		path.setSubject(subject);
		path.setAnalysisSource("FALLBACK");
		path.setAiSummary(mastery.isEmpty()
				? "Start with the introductory topics, then work through the more advanced ones."
				: "Topics with lower recorded mastery come first so you can focus your review.");
		for (int index = 0; index < topics.size(); index++) {
			Topic topic = topics.get(index);
			LearningPathItem step = new LearningPathItem();
			step.setLearningPath(path);
			step.setTopic(topic);
			step.setDifficulty(topic.getDifficulty());
			step.setOrderNumber(index + 1);
			Integer score = mastery.get(topic.getId());
			if (score != null) {
				step.setRecommendation("Recorded mastery: " + score + "%. Review the topic and check what you remember.");
			}
			path.getItems().add(step);
		}
		paths.save(path);
		return true;
	}

	@Transactional
	public void setCompleted(Long studentId, Long subjectId, Long itemId, boolean completed) {
		Student student = lockStudent(studentId);
		assignedSubject(student, subjectId);
		var path = paths.findFirstByStudentIdAndSubjectIdOrderByCreatedAtDescIdDesc(studentId, subjectId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Learning path not found."));
		path.getItems().stream().filter(step -> Objects.equals(step.getId(), itemId)).findFirst()
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Learning path step not found."))
				.setCompleted(completed);
	}

	private Student lockStudent(Long studentId) {
		return students.findLockedById(studentId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student account not found."));
	}

	private Subject assignedSubject(Student student, Long subjectId) {
		return student.getAssignedSubjects().stream().filter(subject -> subject.getId().equals(subjectId)).findFirst()
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Subject not found."));
	}

	public record Overview(Student student, List<Subject> subjects, Subject subject, LearningPath path, boolean canCreate) {}
}
