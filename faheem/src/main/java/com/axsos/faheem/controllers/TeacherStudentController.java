package com.axsos.faheem.controllers;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import jakarta.validation.Valid;
import jakarta.validation.groups.Default;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.axsos.faheem.forms.StudentCreationForm;
import com.axsos.faheem.forms.StudentEditForm;
import com.axsos.faheem.models.Student;
import com.axsos.faheem.models.Subject;
import com.axsos.faheem.models.Teacher;
import com.axsos.faheem.repositories.StudentRepository;
import com.axsos.faheem.repositories.TeacherRepository;
import com.axsos.faheem.services.TeacherStudentService;

@Controller
@RequestMapping("/teacher/students")
public class TeacherStudentController {

	private final StudentRepository studentRepository;
	private final TeacherRepository teacherRepository;
	private final PasswordEncoder passwordEncoder;
	private final TeacherStudentService studentService;

	public TeacherStudentController(StudentRepository studentRepository,
			TeacherRepository teacherRepository, PasswordEncoder passwordEncoder, TeacherStudentService studentService) {
		this.studentRepository = studentRepository;
		this.teacherRepository = teacherRepository;
		this.passwordEncoder = passwordEncoder;
		this.studentService = studentService;
	}

	@GetMapping({"", "/"})
	public String students(Authentication authentication, Model model) {
		Teacher teacher = currentTeacher(authentication);
		model.addAttribute("form", new StudentCreationForm());
		addBothLists(model, teacher);
		model.addAttribute("teacherName", teacher.getFirstName());
		return "teacher-students";
	}

	@PostMapping
	public String createStudent(@Validated({Default.class, StudentCreationForm.OnCreate.class})
			@ModelAttribute("form") StudentCreationForm form,
			BindingResult bindingResult, Authentication authentication, Model model) {
		List<String> errors = new ArrayList<>();
		if (form.getUsername() != null && studentRepository.existsByUsername(form.getUsername().trim())) {
			errors.add("That username is already in use.");
		}
		bindingResult.getAllErrors().forEach(error -> errors.add(error.getDefaultMessage()));

		if (!errors.isEmpty()) {
			Teacher teacher = currentTeacher(authentication);
			model.addAttribute("errors", errors);
			addBothLists(model, teacher);
			model.addAttribute("teacherName", teacher.getFirstName());
			return "teacher-students";
		}

		Student student = new Student();
		student.setFirstName(form.getFirstName().trim());
		student.setLastName(form.getLastName().trim());
		student.setUsername(form.getUsername().trim());
		student.setPassword(passwordEncoder.encode(form.getPassword()));
		// Student owns the join table, so adding here is what creates the link
		student.getTeachers().add(currentTeacher(authentication));
		studentRepository.save(student);

		return "redirect:/teacher/students?created";
	}

	@GetMapping("/{id}")
	public String details(@PathVariable Long id, Authentication authentication, Model model) {
		Teacher teacher = teacherWithSubjects(authentication);
		Student student = findStudent(id);
		StudentEditForm form = new StudentEditForm();
		form.setFirstName(student.getFirstName());
		form.setLastName(student.getLastName());
		form.setUsername(student.getUsername());
		form.setSubjectIds(student.getAssignedSubjects().stream().map(Subject::getId).toList());
		model.addAttribute("form", form);
		return showDetails(student, teacher, model, List.of());
	}

	@PostMapping("/{id}")
	public String update(@PathVariable Long id, @Valid @ModelAttribute("form") StudentEditForm form,
			BindingResult bindingResult, Authentication authentication, Model model, RedirectAttributes redirect) {
		Teacher teacher = teacherWithSubjects(authentication);
		Student student = findStudent(id);
		List<String> errors = new ArrayList<>();
		bindingResult.getAllErrors().forEach(error -> errors.add(error.getDefaultMessage()));
		if (form.getPassword() != null && (form.getPassword().isBlank()
				|| form.getPassword().getBytes(StandardCharsets.UTF_8).length > 72)) {
			errors.add("Use at least 8 characters and at most 72 UTF-8 bytes for a new password.");
		}
		if (errors.isEmpty()) {
			try {
				if (studentService.update(id, teacher.getId(), form)) {
					redirect.addFlashAttribute("status", "Student account updated.");
					return "redirect:/teacher/students/" + id;
				}
			} catch (DataIntegrityViolationException exception) {
				if (!studentRepository.existsByUsernameAndIdNot(form.getUsername(), id)) {
					throw exception;
				}
			}
			errors.add("That username is already in use.");
		}
		return showDetails(student, teacher, model, errors);
	}

	@GetMapping("/{id}/delete")
	public String confirmDelete(@PathVariable Long id, Authentication authentication, Model model) {
		Student student = findStudent(id);
		if (!studentService.canManage(id, currentTeacher(authentication).getId())) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only delete your own students.");
		}
		model.addAttribute("student", student);
		return "teacher-student-delete";
	}

	@PostMapping("/{id}/delete")
	public String delete(@PathVariable Long id, Authentication authentication, RedirectAttributes redirect) {
		studentService.delete(id, currentTeacher(authentication).getId());
		redirect.addFlashAttribute("status", "Student account deleted.");
		return "redirect:/teacher/students";
	}

	// ---- a student's teachers -------------------------------------

	@PostMapping("/{id}/roster")
	public String addToRoster(@PathVariable Long id, Authentication authentication, RedirectAttributes redirect) {
		// Refused unless this teacher already teaches the student - see TeacherStudentService.
		Long me = currentTeacher(authentication).getId();
		studentService.addTeacher(id, me, me);
		redirect.addFlashAttribute("status", "Student added to My students.");
		return "redirect:/teacher/students#my-students";
	}

	@PostMapping("/{id}/roster/remove")
	public String removeFromRoster(@PathVariable Long id, Authentication authentication,
			@RequestParam(defaultValue = "false") boolean fromDashboard, @RequestParam(required = false) String search,
			@RequestParam(required = false) Long subjectId, @RequestParam(defaultValue = "false") boolean leastFirst,
			RedirectAttributes redirect) {
		Long me = currentTeacher(authentication).getId();
		studentService.removeTeacher(id, me, me);
		redirect.addFlashAttribute("status", "Student removed from My students.");
		if (fromDashboard) {
			if (search != null && !search.isBlank()) redirect.addAttribute("search", search);
			if (subjectId != null) redirect.addAttribute("subjectId", subjectId);
			redirect.addAttribute("leastFirst", leastFirst);
			return "redirect:/teacher/dashboard#my-students";
		}
		return "redirect:/teacher/students#my-students";
	}

	@PostMapping("/{id}/teachers")
	public String addTeacher(@PathVariable Long id,
			@RequestParam("teacherId") Long teacherId,
			Authentication authentication, RedirectAttributes redirect) {
		studentService.addTeacher(id, currentTeacher(authentication).getId(), teacherId);
		redirect.addFlashAttribute("status", "Teacher added to this student.");
		return "redirect:/teacher/students/" + id;
	}

	@PostMapping("/{id}/teachers/{teacherId}/remove")
	public String removeTeacher(@PathVariable Long id,
			@PathVariable Long teacherId,
			Authentication authentication, RedirectAttributes redirect) {
		studentService.removeTeacher(id, currentTeacher(authentication).getId(), teacherId);
		redirect.addFlashAttribute("status", "Teacher removed from this student.");
		return "redirect:/teacher/students/" + id;
	}

	private String showDetails(Student student, Teacher teacher, Model model, List<String> errors) {
		model.addAttribute("student", student);
		model.addAttribute("errors", errors);
		model.addAttribute("availableSubjects", teacher.getSubjects().stream()
				.sorted(Comparator.comparing(Subject::getName, String.CASE_INSENSITIVE_ORDER)).toList());

		// Load the teachers separately from the student's subjects.
		var studentTeachers = teacherRepository.findDistinctByStudentsId(student.getId()).stream()
				.sorted(Comparator.comparing(Teacher::getFirstName, String.CASE_INSENSITIVE_ORDER)).toList();
		var linkedTeacherIds = studentTeachers.stream().map(Teacher::getId).collect(Collectors.toSet());
		model.addAttribute("canViewProgress", linkedTeacherIds.contains(teacher.getId()));
		// same rule as TeacherStudentService: only the student's own teachers may change them
		model.addAttribute("canManage", linkedTeacherIds.contains(teacher.getId()));
		model.addAttribute("studentTeachers", studentTeachers);
		model.addAttribute("addableTeachers", teacherRepository.findAllByOrderByFirstNameAscLastNameAsc().stream()
				.filter(candidate -> !linkedTeacherIds.contains(candidate.getId()))
				.toList());
		return "teacher-student-details";
	}

	/*
	 * Any teacher may OPEN any student (read-only). Changing one is checked
	 * in TeacherStudentService: only the student's own teachers may.
	 */
	private Student findStudent(Long id) {
		return studentRepository.findWithSubjectsById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student account not found."));
	}

	/** Splits every student into "mine" and "everyone else". */
	private void addBothLists(Model model, Teacher teacher) {
		model.addAttribute("myStudents", studentRepository.findByTeachersIdOrderByFirstNameAsc(teacher.getId()));
		model.addAttribute("otherStudents", studentRepository.findNotTaughtBy(teacher.getId()));
	}

	private Teacher teacherWithSubjects(Authentication authentication) {
		return teacherRepository.findWithSubjectsByEmail(authentication.getName())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Teacher account not found."));
	}

	private Teacher currentTeacher(Authentication authentication) {
		return teacherRepository.findByEmail(authentication.getName())
				.orElseThrow(() -> new IllegalStateException("Authenticated teacher account was not found."));
	}
}
