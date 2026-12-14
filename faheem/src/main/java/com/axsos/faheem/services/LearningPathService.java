package com.axsos.faheem.services;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.axsos.faheem.models.LearningPath;
import com.axsos.faheem.models.LearningPathItem;
import com.axsos.faheem.models.QuizAttempt;
import com.axsos.faheem.models.Student;
import com.axsos.faheem.models.Subject;
import com.axsos.faheem.models.Teacher;
import com.axsos.faheem.repositories.LearningPathRepository;
import com.axsos.faheem.repositories.QuizAttemptRepository;
import com.axsos.faheem.repositories.StudentRepository;
import com.axsos.faheem.repositories.SubjectRepository;
import com.axsos.faheem.repositories.TeacherRepository;

/*
 * Learning paths: a teacher picks one or more of THEIR subjects, in order,
 * for one of THEIR students. Each subject is one step.
 *
 * A step is completed only when the teacher marks an assessment of that
 * subject as Passed (AssessmentReviewService). There is no "Mark complete"
 * button for the student any more.
 */
@Service
public class LearningPathService {

	private static final String[] ORDINALS = {"First", "Second", "Third", "Fourth", "Fifth",
			"Sixth", "Seventh", "Eighth", "Ninth", "Tenth"};

	private final StudentRepository studentRepo;
	private final TeacherRepository teacherRepo;
	private final SubjectRepository subjectRepo;
	private final LearningPathRepository learningPathRepo;
	private final QuizAttemptRepository quizAttemptRepo;

	public LearningPathService(StudentRepository studentRepo, TeacherRepository teacherRepo,
			SubjectRepository subjectRepo, LearningPathRepository learningPathRepo,
			QuizAttemptRepository quizAttemptRepo) {
		this.studentRepo = studentRepo;
		this.teacherRepo = teacherRepo;
		this.subjectRepo = subjectRepo;
		this.learningPathRepo = learningPathRepo;
		this.quizAttemptRepo = quizAttemptRepo;
	}

	// ---- student side ----

	// The student's paths (one per teacher who made one), first made first.
	@Transactional(readOnly = true)
	public List<LearningPath> pathsOf(Long studentId) {
		List<LearningPath> paths = learningPathRepo.findByStudentIdAndAnalysisSourceOrderByCreatedAtAscIdAsc(
				studentId, LearningPath.SUBJECTS);
		paths.forEach(path -> path.getItems().size());
		return paths;
	}

	// The path the student picked on the page, or their first one.
	@Transactional(readOnly = true)
	public LearningPath selected(List<LearningPath> paths, Long pathId) {
		if (paths.isEmpty()) return null;
		if (pathId == null) return paths.getFirst();
		return paths.stream().filter(path -> path.getId().equals(pathId)).findFirst()
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Learning path not found."));
	}
	
	// Retrieve the steps of the selected learning path.
	public List<LearningPathItem> getSteps(LearningPath path) {
	    if (path == null) {
	        return List.of();
	    }

	    return path.getItems();
	}

	// Retrieve the number of completed steps.
	public Long getCompletedSteps(LearningPath path) {
	    if (path == null) {
	        return null;
	    }

	    return path.getCompletedCount();
	}

	// Find the first incomplete step.
	public LearningPathItem getNextStep(List<LearningPathItem> steps) {
	    for (LearningPathItem step : steps) {
	        if (!step.isCompleted()) {
	            return step;
	        }
	    }

	    return null;
	}

	// "First page", "Second page"... then "Page 11" after the tenth.
	public List<String> pageNames(int count) {
		List<String> names = new ArrayList<>();
		for (int i = 0; i < count; i++) names.add(i < ORDINALS.length ? ORDINALS[i] + " page" : "Page " + (i + 1));
		return names;
	}

	// The dashboard's "Right now" card: the first unfinished step of the first path.
	@Transactional(readOnly = true)
	public UpNext upNext(Long studentId) {
		for (LearningPath path : pathsOf(studentId)) {
			List<LearningPathItem> steps = path.getItems();
			for (int index = 0; index < steps.size(); index++) {
				LearningPathItem step = steps.get(index);
				if (!step.isCompleted() && step.getSubject() != null) {
					return new UpNext(path.getId(), step.getSubject().getId(), step.getSubject().getName(),
							index + 1, steps.size());
				}
			}
		}
		return null;
	}

	public record UpNext(Long pathId, Long subjectId, String subjectName, int stepNumber, int stepCount) {}

	// ---- teacher side ----

	// The Learning Paths page: every path this teacher made, newest first.
	@Transactional(readOnly = true)
	public List<LearningPath> pathsByTeacher(Long teacherId) {
		List<LearningPath> paths = learningPathRepo.findByTeacherIdAndAnalysisSourceOrderByCreatedAtDesc(
				teacherId, LearningPath.SUBJECTS);
		paths.forEach(path -> path.getItems().size());
		return paths;
	}

	// Everything the teacher's Learning Paths page needs. studentId picks
	// whose path is open in the form (null = none yet).
	@Transactional(readOnly = true)
	public Map<String, Object> teacherPage(Long teacherId, Long studentId) {
		Map<String, Object> page = new HashMap<>();
		page.put("paths", pathsByTeacher(teacherId));
		page.put("students", studentRepo.findByTeachersIdOrderByFirstNameAsc(teacherId));
		page.put("subjects", subjectRepo.findByTeacherIdOrderByNameAsc(teacherId));
		if (studentId != null) {
			Student student = studentRepo.findWithSubjectsByIdAndTeachersId(studentId, teacherId)
					.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student is not on your roster."));
			LearningPath path = pathFor(teacherId, studentId);
			page.put("student", student);
			page.put("path", path);
			page.put("order", order(path));
		} else {
			page.put("order", new HashMap<Long, Integer>());
		}
		return page;
	}

	/*
	 * Reads the form: a field "step_<subjectId>" holds the position the
	 * teacher typed for that subject (blank = not in the path). Returns the
	 * subject ids sorted by position.
	 */
	public List<Long> orderFromForm(Map<String, String> fields) {
		Map<Integer, Long> ordered = new java.util.TreeMap<>();
		for (Map.Entry<String, String> field : fields.entrySet()) {
			if (!field.getKey().startsWith("step_") || field.getValue() == null || field.getValue().isBlank()) continue;
			int position;
			Long subjectId;
			try {
				position = Integer.parseInt(field.getValue().strip());
				subjectId = Long.valueOf(field.getKey().substring("step_".length()));
			} catch (NumberFormatException exception) {
				throw new IllegalArgumentException("Type a whole number for each subject you include.");
			}
			if (position < 1 || ordered.putIfAbsent(position, subjectId) != null) {
				throw new IllegalArgumentException("Give each subject a different position: 1, 2, 3...");
			}
		}
		return new ArrayList<>(ordered.values());
	}

	// The path this teacher gave this student, or null.
	@Transactional(readOnly = true)
	public LearningPath pathFor(Long teacherId, Long studentId) {
		ownStudent(teacherId, studentId);
		LearningPath path = learningPathRepo.findFirstByStudentIdAndTeacherIdAndAnalysisSourceOrderByIdDesc(
				studentId, teacherId, LearningPath.SUBJECTS).orElse(null);
		if (path != null) path.getItems().size();
		return path;
	}

	// subject id -> position (1, 2, 3...) in the teacher's current path for the student
	public Map<Long, Integer> order(LearningPath path) {
		Map<Long, Integer> order = new HashMap<>();
		if (path != null) {
			for (LearningPathItem item : path.getItems()) {
				if (item.getSubject() != null) order.put(item.getSubject().getId(), item.getOrderNumber());
			}
		}
		return order;
	}

	/*
	 * Creates or replaces the teacher's path for a student. subjectIds is
	 * the chosen subjects in order. Only the teacher's own subjects and own
	 * students are accepted. A subject that stays in the path keeps its
	 * progress (completed, gold pack); a removed one is deleted.
	 */
	@Transactional
	public LearningPath save(Long teacherId, Long studentId, List<Long> subjectIds) {
		Student student = studentRepo.findLockedById(studentId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student account not found."));
		if (!student.isTaughtBy(teacherId)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Student is not on your roster.");
		}
		if (subjectIds == null || subjectIds.isEmpty()) {
			throw new IllegalArgumentException("Pick at least one subject.");
		}
		if (new LinkedHashSet<>(subjectIds).size() != subjectIds.size()) {
			throw new IllegalArgumentException("Each subject can be in the path only once.");
		}
		Teacher teacher = teacherRepo.findById(teacherId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Teacher account not found."));
		List<Subject> chosen = new ArrayList<>();
		for (Long subjectId : subjectIds) {
			chosen.add(subjectRepo.findByIdAndTeacherId(subjectId, teacherId)
					.orElseThrow(() -> new IllegalArgumentException("Pick only your own subjects.")));
		}
		LearningPath path = learningPathRepo.findFirstByStudentIdAndTeacherIdAndAnalysisSourceOrderByIdDesc(
				studentId, teacherId, LearningPath.SUBJECTS).orElseGet(LearningPath::new);
		path.setStudent(student);
		path.setTeacher(teacher);
		path.setAnalysisSource(LearningPath.SUBJECTS);
		path.setAiSummary("Follow the subjects in the order your teacher chose.");

		Map<Long, LearningPathItem> existing = new HashMap<>();
		for (LearningPathItem item : path.getItems()) {
			if (item.getSubject() != null) existing.put(item.getSubject().getId(), item);
		}
		Set<Long> keep = new HashSet<>(subjectIds);
		path.getItems().removeIf(item -> item.getSubject() == null || !keep.contains(item.getSubject().getId()));
		List<LearningPathItem> ordered = new ArrayList<>();
		for (int index = 0; index < chosen.size(); index++) {
			Subject subject = chosen.get(index);
			LearningPathItem step = existing.get(subject.getId());
			if (step == null) {
				step = new LearningPathItem();
				step.setSubject(subject);
				step.setLearningPath(path);
				// already passed an assessment in this subject: the step starts done
				step.setCompleted(quizAttemptRepo.existsByStudentIdAndSubjectIdAndReviewStatus(
						studentId, subject.getId(), QuizAttempt.PASSED));
			}
			step.setOrderNumber(index + 1);
			ordered.add(step);
		}
		path.getItems().clear();
		path.getItems().addAll(ordered);
		// Assigning a path also assigns its subjects, so the student can open them.
		for (Subject subject : chosen) {
			if (student.getAssignedSubjects().stream().noneMatch(item -> item.getId().equals(subject.getId()))) {
				student.getAssignedSubjects().add(subject);
			}
		}
		return learningPathRepo.save(path);
	}

	@Transactional
	public void delete(Long teacherId, Long pathId) {
		LearningPath path = learningPathRepo.findByIdAndTeacherId(pathId, teacherId)
				.filter(item -> LearningPath.SUBJECTS.equals(item.getAnalysisSource()))
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Learning path not found."));
		learningPathRepo.delete(path);
	}

	// Called by AssessmentReviewService when a teacher passes an assessment:
	// completes every step of the student's paths in that subject.
	// Returns how many steps were newly completed.
	@Transactional
	public int completeSteps(Long studentId, Long subjectId) {
		int count = 0;
		for (LearningPath path : learningPathRepo.findByStudentIdAndAnalysisSourceOrderByCreatedAtAscIdAsc(
				studentId, LearningPath.SUBJECTS)) {
			for (LearningPathItem step : path.getItems()) {
				if (!step.isCompleted() && step.getSubject() != null && step.getSubject().getId().equals(subjectId)) {
					step.setCompleted(true);
					count++;
				}
			}
		}
		return count;
	}

	private void ownStudent(Long teacherId, Long studentId) {
		studentRepo.findWithSubjectsByIdAndTeachersId(studentId, teacherId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student is not on your roster."));
	}
}
