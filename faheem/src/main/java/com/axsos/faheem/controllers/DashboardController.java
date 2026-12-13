package com.axsos.faheem.controllers;

import java.security.Principal;
import java.util.Comparator;
import java.util.Locale;

import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import com.axsos.faheem.repositories.AssessmentRepository;
import com.axsos.faheem.repositories.QuestionReportRepository;
import com.axsos.faheem.repositories.ShopPurchaseRepository;
import com.axsos.faheem.repositories.StudentRepository;
import com.axsos.faheem.repositories.StudentRepository.TeacherDashboardStudent;
import com.axsos.faheem.repositories.SubjectRepository;
import com.axsos.faheem.repositories.TeacherRepository;
import com.axsos.faheem.services.AssessmentReviewService;

@Controller
public class DashboardController {
	private final TeacherRepository teachers;
	private final AssessmentRepository assessments;
	private final StudentRepository students;
	private final SubjectRepository subjects;
	private final ShopPurchaseRepository purchases;
	private final QuestionReportRepository reports;
	private final AssessmentReviewService reviews;

	public DashboardController(TeacherRepository teachers, AssessmentRepository assessments,
			StudentRepository students, SubjectRepository subjects, ShopPurchaseRepository purchases,
			QuestionReportRepository reports, AssessmentReviewService reviews) {
		this.teachers = teachers;
		this.assessments = assessments;
		this.students = students;
		this.subjects = subjects;
		this.purchases = purchases;
		this.reports = reports;
		this.reviews = reviews;
	}

	@GetMapping("/teacher/dashboard")
	public String teacherDashboard(Principal principal, @RequestParam(defaultValue = "") String search,
			@RequestParam(required = false) Long subjectId, @RequestParam(defaultValue = "true") boolean leastFirst,
			Model model) {
		var teacher = teachers.findByEmail(principal.getName())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Teacher account not found."));
		var teacherSubjects = subjects.findByTeacherIdOrderByNameAsc(teacher.getId());
		Long selectedSubject = teacherSubjects.stream().anyMatch(subject -> subject.getId().equals(subjectId))
				? subjectId : null;
		String term = search.strip();

		String displayName = (teacher.getFirstName().strip() + " " + teacher.getLastName().strip()).strip();
		model.addAttribute("teacherDisplayName", displayName.isEmpty() ? teacher.getEmail() : displayName);
		model.addAttribute("teacherDashboard", true);
		model.addAttribute("topStudent", students.findTopRosterStudents(teacher.getId(), PageRequest.of(0, 1))
				.stream().findFirst().filter(student -> student.getTotalXp() > 0 || student.getActivityCount() > 0)
				.orElse(null));
		model.addAttribute("teacher", teacher);
		model.addAttribute("requests", purchases.findOpenForTeacher(teacher.getId()));
		model.addAttribute("reports", reports.findOpenForTeacher(teacher.getId()));
		model.addAttribute("reviews", reviews.waitingForTeacher(teacher.getId()));
		model.addAttribute("passMark", AssessmentReviewService.PASS_MARK);
		model.addAttribute("drafts", assessments.findBySubjectTeacherIdAndPublishedFalseOrderByIdDesc(teacher.getId()));
		model.addAttribute("subjects", teacherSubjects);
		model.addAttribute("selectedSubject", selectedSubject);
		model.addAttribute("search", term);
		var roster = students.findTeacherDashboardRoster(teacher.getId(), term.toLowerCase(Locale.ROOT), selectedSubject);
		model.addAttribute("leastFirst", leastFirst);
		model.addAttribute("roster", leastFirst ? roster.stream()
				.sorted(Comparator.comparingInt(TeacherDashboardStudent::getTotalXp)
						.thenComparingLong(TeacherDashboardStudent::getActivityCount)).toList() : roster);
		return "teacherDashboard";
	}
}
