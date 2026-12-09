package com.axsos.faheem.controllers;

import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.axsos.faheem.models.Student;
import com.axsos.faheem.models.Subject;
import com.axsos.faheem.models.Topic;
import com.axsos.faheem.services.StudentProgressService;
import com.axsos.faheem.services.StudentService;
import com.axsos.faheem.services.SubjectService;
import com.axsos.faheem.services.TopicService;

/**
 * The student's side of subjects.
 *
 *   /student/subjects        the explorer - a card per subject
 *   /student/subjects/{id}   one subject, its mastery and its topics
 *
 * Both sit behind hasRole("STUDENT") in SecurityConfig, so only a
 * signed-in student reaches them.
 */
@Controller
public class StudentSubjectController {

	private final StudentService studentService;
	private final SubjectService subjectService;
	private final TopicService topicService;
	private final StudentProgressService progressService;

	public StudentSubjectController(StudentService studentService,
	                                SubjectService subjectService,
	                                TopicService topicService,
	                                StudentProgressService progressService) {
		this.studentService = studentService;
		this.subjectService = subjectService;
		this.topicService = topicService;
		this.progressService = progressService;
	}

	// ----------------------------------------------------------------
	// Subject explorer
	// ----------------------------------------------------------------

	@GetMapping("/student/subjects")
	public String subjects(Principal principal, Model model) {

		// Principal is whoever is signed in. Spring Security fills it in.
		Student student = studentService.findByUsername(principal.getName());
		if (student == null) {
			return "redirect:/login?logout";
		}

		List<Subject> subjects = subjectService.findForStudent(student.getId());

		// one database call for every mastery number on this page
		Map<Long, Integer> masteryByTopic = progressService.masteryByTopic(student.getId());

		/*
		 * Lookup maps for the page: subjectId -> mastery, topic count,
		 * and how many topics are weak.
		 *
		 * A JSP cannot do arithmetic, so the averaging happens here and
		 * the page just reads ${masteryBySubject[subject.id]}.
		 */
		Map<Long, Integer> masteryBySubject = new HashMap<>();
		Map<Long, Integer> topicCountBySubject = new HashMap<>();
		Map<Long, Integer> weakCountBySubject = new HashMap<>();

		for (Subject subject : subjects) {
			List<Topic> topics = topicService.findBySubject(subject.getId());
			topicCountBySubject.put(subject.getId(), topics.size());
			masteryBySubject.put(subject.getId(), progressService.averageMastery(topics, masteryByTopic));
			weakCountBySubject.put(subject.getId(), progressService.weakTopics(topics, masteryByTopic).size());
		}

		model.addAttribute("student", student);
		model.addAttribute("subjects", subjects);
		model.addAttribute("masteryBySubject", masteryBySubject);
		model.addAttribute("topicCountBySubject", topicCountBySubject);
		model.addAttribute("weakCountBySubject", weakCountBySubject);
		model.addAttribute("weakBelow", StudentProgressService.WEAK_BELOW);
		model.addAttribute("masteredFrom", StudentProgressService.MASTERED_FROM);

		return "studentSubjects";
	}

	// ----------------------------------------------------------------
	// One subject, in detail
	// ----------------------------------------------------------------

	@GetMapping("/student/subjects/{id}")
	public String subjectDetails(@PathVariable("id") Long id, Principal principal, Model model) {

		Student student = studentService.findByUsername(principal.getName());
		if (student == null) {
			return "redirect:/login?logout";
		}

		Subject subject = subjectService.findById(id);

		/*
		 * The guard. hasRole("STUDENT") only proves they are A student,
		 * not that this subject is theirs. Without this, anyone could
		 * type /student/subjects/7 and read a subject they were never
		 * assigned.
		 */
		if (subject == null || !subjectService.isAssignedTo(id, student.getId())) {
			return "redirect:/student/subjects";
		}

		List<Topic> topics = topicService.findBySubject(id);
		Map<Long, Integer> masteryByTopic = progressService.masteryByTopic(student.getId());

		model.addAttribute("student", student);
		model.addAttribute("subject", subject);
		model.addAttribute("topics", topics);
		model.addAttribute("masteryByTopic", masteryByTopic);
		model.addAttribute("overallMastery", progressService.averageMastery(topics, masteryByTopic));
		List<Topic> weak = progressService.weakTopics(topics, masteryByTopic);
		model.addAttribute("weakTopics", weak);
		// the count separately: a JSP cannot call .size() on a List
		model.addAttribute("weakCount", weak.size());

		// the thresholds, so the page bands its bars the same way the service does
		model.addAttribute("weakBelow", StudentProgressService.WEAK_BELOW);
		model.addAttribute("masteredFrom", StudentProgressService.MASTERED_FROM);

		return "subjectDetails";
	}

	// ----------------------------------------------------------------
	// TEMPORARY: so the buttons have somewhere to go until the quiz and
	// practice pages exist. Delete these three handlers and
	// comingNext.jsp when the real pages land.
	// ----------------------------------------------------------------

	@GetMapping("/student/quiz/diagnostic/{subjectId}")
	public String diagnosticPlaceholder(@PathVariable("subjectId") Long subjectId, Model model) {
		Subject subject = subjectService.findById(subjectId);
		model.addAttribute("heading", "Diagnostic quiz");
		model.addAttribute("detail", subject == null ? "" : subject.getName());
		model.addAttribute("backUrl", "/student/subjects/" + subjectId);
		return "comingNext";
	}

	@GetMapping("/student/practice/subject/{subjectId}")
	public String subjectPracticePlaceholder(@PathVariable("subjectId") Long subjectId, Model model) {
		Subject subject = subjectService.findById(subjectId);
		model.addAttribute("heading", "Practice");
		model.addAttribute("detail", subject == null ? "" : subject.getName());
		model.addAttribute("backUrl", "/student/subjects/" + subjectId);
		return "comingNext";
	}

	@GetMapping("/student/practice/topic/{topicId}")
	public String topicPracticePlaceholder(@PathVariable("topicId") Long topicId, Model model) {
		Topic topic = topicService.findById(topicId);
		model.addAttribute("heading", "Practice");
		model.addAttribute("detail", topic == null ? "" : topic.getName());
		model.addAttribute("backUrl",
			topic == null ? "/student/subjects" : "/student/subjects/" + topic.getSubject().getId());
		return "comingNext";
	}
}
