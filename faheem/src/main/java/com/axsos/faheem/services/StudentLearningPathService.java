package com.axsos.faheem.services;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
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

@Service
public class StudentLearningPathService {
	private static final String TEACHER = "TEACHER";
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
		var assignedIds = paths.assignedSubjectIds(studentId, TEACHER);
		List<Subject> subjects = student.getAssignedSubjects().stream()
				.filter(subject -> assignedIds.contains(subject.getId()))
				.sorted(Comparator.comparing(Subject::getName, String.CASE_INSENSITIVE_ORDER)).toList();
		Subject subject = subjectId == null ? subjects.stream().findFirst().orElse(null) : assignedSubject(student, subjectId);
		if (subject == null) {
			return new Overview(student, subjects, null, null);
		}
		return new Overview(student, subjects, subject, assignedPath(studentId, subject.getId()).orElse(null));
	}

	@Transactional(readOnly = true)
	public Assignment assignment(Long teacherId, Long studentId, Long subjectId) {
		Student student = students.findWithSubjectsByIdAndTeachersId(studentId, teacherId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student is not on your roster."));
		var subjects = student.getAssignedSubjects().stream()
				.filter(subject -> subject.getTeacher().getId().equals(teacherId))
				.sorted(Comparator.comparing(Subject::getName, String.CASE_INSENSITIVE_ORDER)).toList();
		Subject selected = subjectId == null ? subjects.stream().findFirst().orElse(null)
				: subjects.stream().filter(subject -> subject.getId().equals(subjectId)).findFirst()
						.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Subject is not assigned."));
		var topics = selected == null ? List.<Topic>of()
				: selected.getTopics().stream().sorted(Comparator.comparing(Topic::getName)).toList();
		var current = selected == null ? null : assignedPath(studentId, selected.getId()).orElse(null);
		var order = new HashMap<Long, Integer>();
		if (current != null) current.getItems().forEach(item -> order.put(item.getTopic().getId(), item.getOrderNumber()));
		return new Assignment(student, subjects, selected, topics, order);
	}

	@Transactional
	public void assign(Long teacherId, Long studentId, Long subjectId, List<Long> topicIds) {
		Student student = lockStudent(studentId);
		if (student.getTeachers().stream().noneMatch(teacher -> teacher.getId().equals(teacherId))) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Student is not on your roster.");
		}
		Subject subject = assignedSubject(student, subjectId);
		if (!subject.getTeacher().getId().equals(teacherId)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Subject is not assigned.");
		}
		var available = subject.getTopics().stream().collect(Collectors.toMap(Topic::getId, topic -> topic));
		if (topicIds.isEmpty() || topicIds.stream().distinct().count() != topicIds.size()
				|| !available.keySet().containsAll(topicIds)) {
			throw new IllegalArgumentException("Select at least one topic from this subject and give each a different position.");
		}
		LearningPath path = assignedPath(studentId, subjectId).orElseGet(LearningPath::new);
		path.setStudent(student);
		path.setSubject(subject);
		path.setAnalysisSource(TEACHER);
		path.setAiSummary("Follow the topics in the order your teacher assigned.");
		var existing = path.getItems().stream().collect(Collectors.toMap(
				item -> item.getTopic().getId(), item -> item));
		path.getItems().removeIf(item -> !topicIds.contains(item.getTopic().getId()));
		for (int index = 0; index < topicIds.size(); index++) {
			Long topicId = topicIds.get(index);
			var step = existing.get(topicId);
			if (step == null) {
				step = new LearningPathItem();
				path.getItems().add(step);
			}
			step.setLearningPath(path);
			step.setTopic(available.get(topicId));
			step.setOrderNumber(index + 1);
		}
		paths.save(path);
	}

	@Transactional
	public void setCompleted(Long studentId, Long subjectId, Long itemId, boolean completed) {
		Student student = lockStudent(studentId);
		assignedSubject(student, subjectId);
		var path = assignedPath(studentId, subjectId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Learning path not found."));
		path.getItems().stream().filter(step -> Objects.equals(step.getId(), itemId)).findFirst()
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Learning path step not found."))
				.setCompleted(completed);
	}

	// Called by AssessmentReviewService when a teacher passes an assessment:
	// marks complete every step of the student's path in this subject whose
	// topic is in topicIds. Returns how many steps were newly completed.
	// No path for the subject means nothing to complete.
	@Transactional
	public int completeSteps(Long studentId, Long subjectId, Set<Long> topicIds) {
		lockStudent(studentId);
		var path = assignedPath(studentId, subjectId).orElse(null);
		if (path == null) return 0;
		int count = 0;
		for (LearningPathItem step : path.getItems()) {
			if (!step.isCompleted() && topicIds.contains(step.getTopic().getId())) {
				step.setCompleted(true);
				count++;
			}
		}
		return count;
	}

	private Student lockStudent(Long studentId) {
		return students.findLockedById(studentId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student account not found."));
	}

	private Subject assignedSubject(Student student, Long subjectId) {
		return student.getAssignedSubjects().stream().filter(subject -> subject.getId().equals(subjectId)).findFirst()
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Subject not found."));
	}

	private Optional<LearningPath> assignedPath(Long studentId, Long subjectId) {
		return paths.findFirstByStudentIdAndSubjectIdAndAnalysisSourceOrderByCreatedAtDescIdDesc(studentId, subjectId, TEACHER);
	}

	// The dashboard's "Up next" card: the first step not yet completed, in
	// the first subject (A to Z) whose learning path still has one.
	// Returns null when every path is finished or no path is assigned.
	@Transactional(readOnly = true)
	public UpNext upNext(Long studentId) {
		Overview overview = overview(studentId, null);
		for (Subject subject : overview.subjects()) {
			LearningPath path = assignedPath(studentId, subject.getId()).orElse(null);
			if (path == null) continue;
			List<LearningPathItem> steps = path.getItems();
			for (int index = 0; index < steps.size(); index++) {
				LearningPathItem step = steps.get(index);
				if (!step.isCompleted()) {
					return new UpNext(subject.getId(), subject.getName(), step.getTopic().getName(),
							index + 1, steps.size());
				}
			}
		}
		return null;
	}

	public record UpNext(Long subjectId, String subjectName, String topicName, int stepNumber, int stepCount) {}

	public record Overview(Student student, List<Subject> subjects, Subject subject, LearningPath path) {}

	public record Assignment(Student student, List<Subject> subjects, Subject subject,
			List<Topic> topics, Map<Long, Integer> order) {}
}
