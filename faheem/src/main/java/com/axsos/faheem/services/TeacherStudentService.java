package com.axsos.faheem.services;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.axsos.faheem.forms.StudentCreationForm;
import com.axsos.faheem.forms.StudentEditForm;
import com.axsos.faheem.models.QuizAttempt;
import com.axsos.faheem.models.Student;
import com.axsos.faheem.models.Subject;
import com.axsos.faheem.models.Teacher;
import com.axsos.faheem.repositories.QuestionReportRepository;
import com.axsos.faheem.repositories.QuizAttemptRepository;
import com.axsos.faheem.repositories.ShopPurchaseRepository;
import com.axsos.faheem.repositories.StudentRepository;
import com.axsos.faheem.repositories.SubjectRepository;
import com.axsos.faheem.repositories.TeacherRepository;

/*
 * A teacher's students. A teacher only reaches students linked to them
 * (student_teachers): every method checks it, so typing another id in the
 * address bar gives "not found".
 */
@Service
public class TeacherStudentService {

	private final StudentRepository studentRepo;
	private final TeacherRepository teacherRepo;
	private final SubjectRepository subjectRepo;
	private final QuizAttemptRepository quizAttemptRepo;
	private final ShopPurchaseRepository shopPurchaseRepo;
	private final QuestionReportRepository questionReportRepo;
	private final StudentService studentService;
	private final SchoolYearProgressService progressService;
	private final PasswordEncoder passwordEncoder;

	public TeacherStudentService(StudentRepository studentRepo, TeacherRepository teacherRepo,
			SubjectRepository subjectRepo, QuizAttemptRepository quizAttemptRepo,
			ShopPurchaseRepository shopPurchaseRepo, QuestionReportRepository questionReportRepo,
			StudentService studentService, SchoolYearProgressService progressService, PasswordEncoder passwordEncoder) {
		this.studentRepo = studentRepo;
		this.teacherRepo = teacherRepo;
		this.subjectRepo = subjectRepo;
		this.quizAttemptRepo = quizAttemptRepo;
		this.shopPurchaseRepo = shopPurchaseRepo;
		this.questionReportRepo = questionReportRepo;
		this.studentService = studentService;
		this.progressService = progressService;
		this.passwordEncoder = passwordEncoder;
	}

	public List<Student> roster(Long teacherId) {
		return studentRepo.findByTeachersIdOrderByFirstNameAsc(teacherId);
	}

	// One of the teacher's students (with their subjects), or 404.
	public Student ownStudent(Long teacherId, Long studentId) {
		return studentRepo.findWithSubjectsByIdAndTeachersId(studentId, teacherId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student account not found."));
	}

	// The checks the form annotations cannot do. Empty list = OK.
	public List<String> problemsWith(StudentCreationForm form) {
		List<String> problems = new ArrayList<>();
		if (form.getUsername() != null && studentRepo.existsByUsername(form.getUsername().trim())) {
			problems.add("That username is already in use.");
		}
		if (form.getPassword() != null && form.getPassword().getBytes(StandardCharsets.UTF_8).length > 72) {
			problems.add("The password must be at most 72 bytes.");
		}
		return problems;
	}

	// A new student, linked to this teacher.
	@Transactional
	public Student create(Long teacherId, StudentCreationForm form) {
		Teacher teacher = teacherRepo.findById(teacherId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Teacher account not found."));
		Student student = new Student();
		student.setFirstName(form.getFirstName().trim());
		student.setLastName(form.getLastName().trim());
		student.setUsername(form.getUsername().trim());
		student.setPassword(passwordEncoder.encode(form.getPassword()));
		// Student owns the join table, so adding here is what creates the link
		student.getTeachers().add(teacher);
		return studentRepo.save(student);
	}

	public StudentEditForm editForm(Student student, Long teacherId) {
		StudentEditForm form = new StudentEditForm();
		form.setFirstName(student.getFirstName());
		form.setLastName(student.getLastName());
		form.setUsername(student.getUsername());
		form.setSubjectIds(student.getAssignedSubjects().stream()
				.filter(subject -> subject.getTeacher().getId().equals(teacherId)).map(Subject::getId).toList());
		return form;
	}

	public List<String> problemsWith(StudentEditForm form, Long studentId) {
		List<String> problems = new ArrayList<>();
		if (form.getPassword() != null && (form.getPassword().isBlank()
				|| form.getPassword().getBytes(StandardCharsets.UTF_8).length > 72)) {
			problems.add("Use at least 8 characters and at most 72 UTF-8 bytes for a new password.");
		}
		if (form.getUsername() != null && studentRepo.existsByUsernameAndIdNot(form.getUsername().trim(), studentId)) {
			problems.add("That username is already in use.");
		}
		return problems;
	}

	/*
	 * Saves the edit form. The subjects on offer are the acting teacher's own
	 * subjects; subjects of other teachers stay assigned and untouched.
	 */
	@Transactional
	public void update(Long teacherId, Long studentId, StudentEditForm form) {
		Student student = locked(teacherId, studentId);
		Set<Long> selectedIds = new HashSet<>(form.getSubjectIds() == null ? List.of() : form.getSubjectIds());
		List<Subject> own = subjectRepo.findByTeacherIdOrderByNameAsc(teacherId);
		List<Subject> selected = own.stream().filter(subject -> selectedIds.contains(subject.getId())).toList();
		if (selected.size() != selectedIds.size()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A selected subject is unavailable.");
		}
		student.setFirstName(form.getFirstName().trim());
		student.setLastName(form.getLastName().trim());
		student.setUsername(form.getUsername().trim());
		if (form.getPassword() != null) student.setPassword(passwordEncoder.encode(form.getPassword()));
		var assignments = student.getAssignedSubjects();
		assignments.removeIf(subject -> subject.getTeacher().getId().equals(teacherId)
				&& !selectedIds.contains(subject.getId()));
		Set<Long> assignedIds = new HashSet<>(assignments.stream().map(Subject::getId).toList());
		selected.stream().filter(subject -> !assignedIds.contains(subject.getId())).forEach(assignments::add);
	}

	/*
	 * Deletes the student account. Only allowed when this teacher is the
	 * student's ONLY teacher; a student shared with another teacher is only
	 * taken off this teacher's list (removeFromRoster).
	 */
	@Transactional
	public void delete(Long teacherId, Long studentId) {
		Student student = locked(teacherId, studentId);
		if (student.getTeachers().size() > 1) {
			throw new IllegalArgumentException("This student also has another teacher. Use Remove from my list instead.");
		}
		shopPurchaseRepo.deleteAll(shopPurchaseRepo.findByStudentId(studentId));
		questionReportRepo.deleteAll(questionReportRepo.findByStudentId(studentId));
		studentRepo.delete(student);
	}

	// Takes the student off this teacher's list. The account and its work stay.
	@Transactional
	public void removeFromRoster(Long teacherId, Long studentId) {
		Student student = locked(teacherId, studentId);
		student.getTeachers().removeIf(teacher -> teacher.getId().equals(teacherId));
	}

	// ---- the details page ----

	// Every page value for one student's details page.
	@Transactional(readOnly = true)
	public Map<String, Object> details(Long teacherId, Long studentId, Integer schoolYear) {
		Student student = ownStudent(teacherId, studentId);
		List<Subject> ownSubjects = subjectRepo.findByTeacherIdOrderByNameAsc(teacherId);
		List<Subject> studentSubjects = student.getAssignedSubjects().stream()
				.filter(subject -> subject.getTeacher().getId().equals(teacherId))
				.sorted(Comparator.comparing(Subject::getName, String.CASE_INSENSITIVE_ORDER)).toList();
		List<QuizAttempt> attempts = quizAttemptRepo.findByStudentIdAndSubjectTeacherIdOrderByCompletedAtDescIdDesc(
				studentId, teacherId);
		Map<Long, Integer> mastery = studentService.masteryBySubject(studentId);
		long waiting = attempts.stream().filter(QuizAttempt::isReviewable).count();
		long passed = attempts.stream().filter(QuizAttempt::isPassed).count();
		Integer average = attempts.isEmpty() ? null
				: (int) Math.round(attempts.stream().mapToInt(QuizAttempt::getScore).average().orElse(0));
		Map<String, Object> page = new java.util.HashMap<>();
		page.put("student", student);
		page.put("availableSubjects", ownSubjects);
		page.put("studentSubjects", studentSubjects);
		page.put("attempts", attempts);
		page.put("masteryBySubject", mastery);
		page.put("waitingCount", waiting);
		page.put("passedCount", passed);
		page.put("averageScore", average);   // null when there is no try yet
		page.put("chart", progressService.chart(studentId, studentSubjects, schoolYear));
		return page;
	}

	private Student locked(Long teacherId, Long studentId) {
		Student student = studentRepo.findLockedById(studentId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student account not found."));
		if (!student.isTaughtBy(teacherId)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Student account not found.");
		}
		return student;
	}
}
