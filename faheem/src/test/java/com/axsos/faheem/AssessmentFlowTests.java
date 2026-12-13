package com.axsos.faheem;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.axsos.faheem.models.Assessment;
import com.axsos.faheem.models.Question;
import com.axsos.faheem.models.QuizAttempt;
import com.axsos.faheem.models.Subject;
import com.axsos.faheem.repositories.AssessmentRepository;
import com.axsos.faheem.repositories.QuizAttemptRepository;
import com.axsos.faheem.repositories.StudentAnswerRepository;
import com.axsos.faheem.repositories.StudentRepository;
import com.axsos.faheem.repositories.SubjectRepository;
import com.axsos.faheem.repositories.TeacherRepository;
import com.axsos.faheem.services.StudentAssessmentService;

/*
 * The whole assessment journey, through the real controllers:
 * teacher creates -> student sends once -> teacher asks for a retake ->
 * student sends a second, separate try -> teacher passes it -> XP arrives.
 */
class AssessmentFlowTests extends FaheemTestSupport {

	// More than the old limit of 10, to prove there is no cap any more.
	private static final int QUESTIONS = 12;

	@Autowired StudentRepository studentRepo;
	@Autowired TeacherRepository teacherRepo;
	@Autowired SubjectRepository subjectRepo;
	@Autowired AssessmentRepository assessmentRepo;
	@Autowired QuizAttemptRepository quizAttemptRepo;
	@Autowired StudentAnswerRepository studentAnswerRepo;
	@Autowired PlatformTransactionManager transactions;

	@Test
	void oneTryThenReviewThenRetakeThenPassed() throws Exception {
		var teacher = signIn("teacher@faheem.test", "/teacher/dashboard");
		var student = signIn("lina", "/student/dashboard");
		Long linaId = studentRepo.findByUsername("lina").orElseThrow().getId();
		Long assessmentId = createAssessment(teacher, "Fractions check " + System.nanoTime());
		List<Long> questions = questionIds(assessmentId);
		assertEquals(QUESTIONS, questions.size());
		int xpBefore = studentRepo.findById(linaId).orElseThrow().getTotalXp();

		// The student sees it under its subject and can open it.
		mvc.perform(get("/student/assessments").session(student)).andExpect(view().name("student-assessments"));
		mvc.perform(get("/student/assessments/" + assessmentId).session(student))
				.andExpect(view().name("student-assessment-take"));

		// First try: 11 right, 1 wrong.
		var send = form("/student/assessments/" + assessmentId, student).param("token", "token-one");
		for (int i = 0; i < questions.size(); i++) {
			send.param("answer_" + questions.get(i), i == 0 ? "D" : "A");
		}
		mvc.perform(send).andExpect(status().isFound());
		List<QuizAttempt> tries = tries(linaId, assessmentId);
		assertEquals(1, tries.size());
		QuizAttempt first = tries.get(0);
		assertEquals(11, first.getCorrectAnswers());
		assertEquals(92, first.getScore());
		assertEquals(QuizAttempt.WAITING, first.getReviewStatus());
		assertEquals(1, first.getAttemptNumber());
		assertEquals(QUESTIONS, studentAnswerRepo.findByQuizAttemptId(first.getId()).size());
		assertEquals("D", studentAnswerRepo.findByQuizAttemptId(first.getId()).stream()
				.filter(answer -> answer.getQuestion().getId().equals(questions.get(0)))
				.findFirst().orElseThrow().getSelectedAnswer());
		// No XP on submit: it waits for the teacher.
		assertEquals(xpBefore, studentRepo.findById(linaId).orElseThrow().getTotalXp());

		// Pressing send twice (same token) does not make a second try.
		mvc.perform(form("/student/assessments/" + assessmentId, student).param("token", "token-one"))
				.andExpect(redirectedUrl("/student/assessment/" + first.getId() + "/result"));
		// A new try is refused while it waits for review.
		mvc.perform(get("/student/assessments/" + assessmentId).session(student))
				.andExpect(redirectedUrl("/student/assessments")).andExpect(flash().attributeExists("error"));
		mvc.perform(form("/student/assessments/" + assessmentId, student).param("token", "token-two"))
				.andExpect(redirectedUrl("/student/assessments")).andExpect(flash().attributeExists("error"));
		assertEquals(1, tries(linaId, assessmentId).size());

		// Another teacher cannot see or review this try.
		var sara = signIn("sara@faheem.test", "/teacher/dashboard");
		mvc.perform(get("/teacher/attempts/" + first.getId()).session(sara)).andExpect(status().isNotFound());
		mvc.perform(form("/teacher/attempts/" + first.getId() + "/review", sara).param("passed", "true"))
				.andExpect(status().isNotFound());

		// The teacher sees the try and asks for a retake.
		mvc.perform(get("/teacher/attempts/" + first.getId()).session(teacher)).andExpect(view().name("teacher-attempt"));
		mvc.perform(form("/teacher/attempts/" + first.getId() + "/review", teacher).param("passed", "false"))
				.andExpect(flash().attributeExists("status"));
		assertEquals(QuizAttempt.RETAKE, quizAttemptRepo.findById(first.getId()).orElseThrow().getReviewStatus());
		assertEquals(xpBefore, studentRepo.findById(linaId).orElseThrow().getTotalXp());

		// Exactly one new try opens. It is a new record; the first stays as it was.
		mvc.perform(get("/student/assessments/" + assessmentId).session(student))
				.andExpect(view().name("student-assessment-take"));
		var retake = form("/student/assessments/" + assessmentId, student).param("token", "token-three");
		for (Long question : questions) retake.param("answer_" + question, "A");
		mvc.perform(retake).andExpect(status().isFound());
		tries = tries(linaId, assessmentId);
		assertEquals(2, tries.size());
		QuizAttempt second = tries.get(1);
		assertNotEquals(first.getId(), second.getId());
		assertEquals(2, second.getAttemptNumber());
		assertEquals(100, second.getScore());
		QuizAttempt firstAgain = quizAttemptRepo.findById(first.getId()).orElseThrow();
		assertEquals(92, firstAgain.getScore());
		assertEquals(QuizAttempt.RETAKE, firstAgain.getReviewStatus());
		mvc.perform(form("/student/assessments/" + assessmentId, student).param("token", "token-four"))
				.andExpect(flash().attributeExists("error"));
		assertEquals(2, tries(linaId, assessmentId).size());

		// Passed: now, and only now, the XP is added - once.
		mvc.perform(form("/teacher/attempts/" + second.getId() + "/review", teacher).param("passed", "true"))
				.andExpect(flash().attributeExists("status"));
		int expected = xpBefore + QUESTIONS * StudentAssessmentService.XP_PER_CORRECT;
		assertEquals(expected, studentRepo.findById(linaId).orElseThrow().getTotalXp());
		mvc.perform(form("/teacher/attempts/" + second.getId() + "/review", teacher).param("passed", "true"))
				.andExpect(flash().attributeExists("error"));
		assertEquals(expected, studentRepo.findById(linaId).orElseThrow().getTotalXp());

		// Passed is final for the student.
		mvc.perform(get("/student/assessments/" + assessmentId).session(student))
				.andExpect(redirectedUrl("/student/assessments"));
		// The result page shows the try; another student cannot open it.
		mvc.perform(get("/student/assessment/" + second.getId() + "/result").session(student))
				.andExpect(view().name("assessmentResult"));
	}

	@Test
	void anAssessmentStudentsTookCanNoLongerBeEditedOrDeleted() throws Exception {
		var teacher = signIn("teacher@faheem.test", "/teacher/dashboard");
		var student = signIn("lina", "/student/dashboard");
		Long assessmentId = createAssessment(teacher, "Locked check " + System.nanoTime());
		// Before anyone takes it, the teacher can edit it, even past 10 questions.
		var edit = form("/teacher/assessments/" + assessmentId, teacher).param("title", "Renamed check");
		addRows(edit, QUESTIONS + 3);
		mvc.perform(edit).andExpect(redirectedUrl("/teacher/assessments"));
		assertEquals(QUESTIONS + 3, questionIds(assessmentId).size());

		mvc.perform(form("/student/assessments/" + assessmentId, student).param("token", "locked-" + System.nanoTime())
				.param("answer_" + questionIds(assessmentId).get(0), "A")).andExpect(status().isFound());

		var locked = form("/teacher/assessments/" + assessmentId, teacher).param("title", "Changed after");
		addRows(locked, 2);
		mvc.perform(locked).andExpect(view().name("teacher-assessment-edit"));
		assertEquals("Renamed check", assessmentRepo.findById(assessmentId).orElseThrow().getTitle());
		mvc.perform(form("/teacher/assessments/" + assessmentId + "/delete", teacher))
				.andExpect(flash().attributeExists("error"));
		assertTrue(assessmentRepo.findById(assessmentId).isPresent());
	}

	@Test
	void aStudentCannotOpenAnotherTeachersAssessmentOrAnotherStudentsResult() throws Exception {
		var teacher = signIn("teacher@faheem.test", "/teacher/dashboard");
		var lina = signIn("lina", "/student/dashboard");
		var omar = signIn("omar", "/student/dashboard");   // not assigned Bashar's subjects
		Long assessmentId = createAssessment(teacher, "Private check " + System.nanoTime());

		mvc.perform(get("/student/assessments/" + assessmentId).session(omar)).andExpect(status().isNotFound());
		mvc.perform(form("/student/assessments/" + assessmentId, lina).param("token", "private-" + System.nanoTime())
				.param("answer_" + questionIds(assessmentId).get(0), "A")).andExpect(status().isFound());
		Long linaId = studentRepo.findByUsername("lina").orElseThrow().getId();
		Long attemptId = tries(linaId, assessmentId).get(0).getId();
		mvc.perform(get("/student/assessment/" + attemptId + "/result").session(omar)).andExpect(status().isNotFound());
	}

	// ---- helpers ----

	private Long createAssessment(MockHttpSession teacher, String title) throws Exception {
		Long basharId = teacherRepo.findByEmail("teacher@faheem.test").orElseThrow().getId();
		Subject maths = subjectRepo.findByTeacherIdOrderByNameAsc(basharId).stream()
				.filter(subject -> subject.getName().equals("Mathematics")).findFirst().orElseThrow();
		var create = form("/teacher/assessments/manual", teacher)
				.param("subjectId", maths.getId().toString()).param("title", title);
		addRows(create, QUESTIONS);
		mvc.perform(create).andExpect(redirectedUrl("/teacher/assessments"));
		var created = new java.util.ArrayList<Assessment>();
		assessmentRepo.findAll().forEach(created::add);
		Assessment assessment = created.stream().filter(item -> item.getTitle().equals(title)).findFirst().orElseThrow();
		assertTrue(assessment.isPublished());
		assertFalse(assessment.isAiGenerated());
		return assessment.getId();
	}

	// Rows where "A" is always the right answer.
	private static void addRows(org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder form, int count) {
		for (int i = 1; i <= count; i++) {
			form.param("question", "What is " + i + " + " + i + "?")
					.param("a", String.valueOf(i * 2)).param("b", String.valueOf(i * 2 + 1))
					.param("c", String.valueOf(i * 3 + 5)).param("d", String.valueOf(i * 4 + 9))
					.param("correct", "A").param("explanation", i + " + " + i + " = " + (i * 2));
		}
	}

	// The questions are loaded lazily, so they are read inside a short transaction.
	private List<Long> questionIds(Long assessmentId) {
		return new TransactionTemplate(transactions).execute(status ->
				assessmentRepo.findById(assessmentId).orElseThrow().getQuestions().stream().map(Question::getId).toList());
	}

	private List<QuizAttempt> tries(Long studentId, Long assessmentId) {
		return quizAttemptRepo.findByStudentIdAndAssessmentIdOrderByCompletedAtAscIdAsc(studentId, assessmentId);
	}
}
