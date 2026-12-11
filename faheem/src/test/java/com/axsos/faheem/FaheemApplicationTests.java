package com.axsos.faheem;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static java.nio.charset.StandardCharsets.US_ASCII;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.time.Instant;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.IntStream;

import jakarta.persistence.EntityManager;
import jakarta.servlet.DispatcherType;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import com.axsos.faheem.controllers.DashboardController;
import com.axsos.faheem.controllers.PracticeController;
import com.axsos.faheem.controllers.StudentDashboardController;
import com.axsos.faheem.controllers.TeacherAssessmentController;
import com.axsos.faheem.controllers.TeacherStudentController;
import com.axsos.faheem.controllers.TutorController;
import com.axsos.faheem.models.Assessment;
import com.axsos.faheem.models.CurriculumFile;
import com.axsos.faheem.models.PracticeActivity;
import com.axsos.faheem.models.QuizAttempt;
import com.axsos.faheem.models.Student;
import com.axsos.faheem.models.Teacher;
import com.axsos.faheem.models.TutorTurn;
import com.axsos.faheem.repositories.AssessmentRepository;
import com.axsos.faheem.repositories.CurriculumFileRepository;
import com.axsos.faheem.repositories.DailyTriviaQuestionRepository;
import com.axsos.faheem.repositories.StudentRepository;
import com.axsos.faheem.repositories.StudentRepository.TeacherDashboardStudent;
import com.axsos.faheem.repositories.TeacherRepository;
import com.axsos.faheem.repositories.TopicRepository;
import com.axsos.faheem.repositories.TutorTurnRepository;
import com.axsos.faheem.services.TutorService;
import com.axsos.faheem.services.CurriculumService;
import com.axsos.faheem.services.DailyChallengeService;
import com.axsos.faheem.services.GeminiClient;
import com.axsos.faheem.services.OpenTriviaService;
import com.axsos.faheem.services.StudentActivityService;
import com.axsos.faheem.services.StudentLearningPathService;
import com.axsos.faheem.services.StudentPrincipal;
import com.axsos.faheem.services.TeacherAssessmentService;
import com.axsos.faheem.services.TeacherAssessmentService.DraftQuestion;

import tools.jackson.databind.ObjectMapper;

@SpringBootTest(properties = {
		"spring.datasource.url=jdbc:h2:mem:faheem_test;MODE=MySQL;DB_CLOSE_DELAY=-1",
		"spring.datasource.username=sa",
		"spring.datasource.password=",
		"spring.jpa.hibernate.ddl-auto=create-drop"
})
class FaheemApplicationTests {
	@Autowired WebApplicationContext webContext;
	@Autowired FilterChainProxy securityFilters;
	@Autowired StudentRepository students;
	@Autowired TopicRepository topics;
	@Autowired TutorTurnRepository turns;
	@Autowired TutorService tutor;
	@Autowired JdbcTemplate jdbc;
	@Autowired TeacherRepository teachers;
	@Autowired CurriculumService curriculum;
	@Autowired CurriculumFileRepository curriculumFiles;
	@Autowired EntityManager entities;
	@Autowired StudentDashboardController dashboards;
	@Autowired DashboardController teacherDashboard;
	@Autowired TeacherAssessmentController teacherAssessments;
	@Autowired TeacherAssessmentService assessmentAuthoring;
	@Autowired AssessmentRepository assessments;
	@Autowired TeacherStudentController teacherStudents;
	@Autowired TutorController tutorController;
	@Autowired StudentLearningPathService learningPaths;
	@Autowired StudentActivityService activity;
	@Autowired PracticeController practice;
	@Autowired DailyTriviaQuestionRepository dailyQuestions;
	@Autowired org.springframework.transaction.support.TransactionTemplate transactions;
	@Autowired Clock clock;
	@MockitoBean GeminiClient gemini;
	@MockitoBean OpenTriviaService trivia;

	@Test
	void contextLoads() {
	}

	@Test
	@Transactional
	void teacherCanManageTopicsAndReuseAnotherTeachersSubjectIndependently() {
		var owner = teachers.findByEmail("teacher@faheem.test").orElseThrow();
		var other = students.findByUsername("omar").orElseThrow().getTeachers().getFirst();
		var upload = new MockMultipartFile("curriculumFiles", "book.pdf", "application/pdf", "%PDF- test".getBytes(US_ASCII));
		var subject = curriculum.create(owner.getId(), "Sample subject", "Private description", List.of(upload));
		Long id = subject.getId();
		assertTrue(topics.findBySubjectIdOrderByIdAsc(id).isEmpty());
		curriculum.addTopic(owner.getId(), id, "First topic", "Private notes", Difficulty.BEGINNER);
		assertThrows(IllegalArgumentException.class,
				() -> curriculum.addTopic(owner.getId(), id, "first topic", "", Difficulty.BEGINNER));
		assertThrows(ResponseStatusException.class, () -> curriculum.edit(other.getId(), id, "Forbidden", ""));
		assertThrows(ResponseStatusException.class, () -> curriculum.delete(other.getId(), id));

		var copy = curriculum.reuse(other.getId(), id);
		assertEquals("Sample subject", copy.getName());
		assertEquals("First topic", topics.findBySubjectIdOrderByIdAsc(copy.getId()).getFirst().getName());
		Long copiedTopicId = topics.findBySubjectIdOrderByIdAsc(copy.getId()).getFirst().getId();
		assertThrows(ResponseStatusException.class,
				() -> curriculum.deleteTopic(owner.getId(), id, copiedTopicId));
		curriculum.editTopic(other.getId(), copy.getId(), copiedTopicId, "Edited topic", "", Difficulty.INTERMEDIATE);
		assertEquals("Edited topic", topics.findById(copiedTopicId).orElseThrow().getName());
		curriculum.addTopic(other.getId(), copy.getId(), "Temporary topic", "", Difficulty.BEGINNER);
		Long temporaryId = topics.findBySubjectIdOrderByIdAsc(copy.getId()).getLast().getId();
		curriculum.deleteTopic(other.getId(), copy.getId(), temporaryId);
		assertTrue(topics.findById(temporaryId).isEmpty());
		assertEquals("", topics.findBySubjectIdOrderByIdAsc(copy.getId()).getFirst().getDescription());
		assertEquals(0L, curriculumFiles.countBySubjectId(copy.getId()));
		assertThrows(IllegalArgumentException.class, () -> curriculum.reuse(other.getId(), id));
		curriculum.edit(other.getId(), copy.getId(), "New name", "New description");
		assertEquals("New name", curriculum.ownedSubject(other.getId(), copy.getId()).getName());
		assertEquals("Sample subject", curriculum.ownedSubject(owner.getId(), id).getName());

		var student = students.findByUsername("lina").orElseThrow();
		assertThrows(IllegalArgumentException.class,
				() -> curriculum.delete(owner.getId(), student.getAssignedSubjects().getFirst().getId()));
		curriculum.delete(owner.getId(), id);
		entities.flush();
		entities.clear();
		assertThrows(ResponseStatusException.class, () -> curriculum.ownedSubject(owner.getId(), id));
		assertEquals(0L, curriculumFiles.countBySubjectId(id));
		assertEquals(1, topics.findBySubjectIdOrderByIdAsc(copy.getId()).size());
	}

	@Test
	void protectedRequestsWithoutAnAuthenticatedSessionGoToSignIn() throws Exception {
		var mvc = MockMvcBuilders.webAppContextSetup(webContext).addFilters(securityFilters).build();
		mvc.perform(get("/teacher/dashboard"))
				.andExpect(status().isFound()).andExpect(redirectedUrl("/login"));
		mvc.perform(get("/student/dashboard").session(new MockHttpSession()))
				.andExpect(status().isFound()).andExpect(redirectedUrl("/login"));
		mvc.perform(get("/teacher/dashboard").with(request -> {
			request.setDispatcherType(DispatcherType.FORWARD);
			return request;
		})).andExpect(status().isFound()).andExpect(redirectedUrl("/login"));
		mvc.perform(post("/student/dashboard/daily-challenge").with(request -> {
			request.setRequestedSessionId("expired-session");
			request.setRequestedSessionIdValid(false);
			return request;
		})).andExpect(status().isFound()).andExpect(redirectedUrl("/login"));
		mvc.perform(post("/teacher/students")).andExpect(status().isFound()).andExpect(redirectedUrl("/login"));
		mvc.perform(get("/login")).andExpect(status().isOk());
		mvc.perform(post("/register")).andExpect(status().isForbidden());
	}

	@Test
	void signedInSessionsCanOnlyReachControllersForTheirRole() throws Exception {
		var mvc = MockMvcBuilders.webAppContextSetup(webContext).addFilters(securityFilters).build();
		var student = signIn(mvc, "lina", "/student/dashboard");
		var mappings = webContext.getBean("requestMappingHandlerMapping", RequestMappingHandlerMapping.class);
		var teacherGets = mappings.getHandlerMethods().keySet().stream()
				.filter(mapping -> mapping.getMethodsCondition().getMethods().contains(RequestMethod.GET))
				.flatMap(mapping -> mapping.getPatternValues().stream())
				.filter(path -> path.startsWith("/teacher/"))
				.map(path -> path.replaceAll("\\{[^/]+}", "1"))
				.toList();
		assertTrue(!teacherGets.isEmpty());
		for (String path : teacherGets) {
			mvc.perform(get(path).session(student)).andExpect(status().isForbidden());
		}
		mvc.perform(get("/student/dashboard").session(student)).andExpect(status().isOk());
		mvc.perform(get("/login").session(student)).andExpect(redirectedUrl("/student/dashboard"));
		mvc.perform(post("/student/dashboard/daily-challenge").session(student)).andExpect(status().isForbidden());

		var teacher = signIn(mvc, "teacher@faheem.test", "/teacher/dashboard");
		mvc.perform(get("/teacher/dashboard").session(teacher)).andExpect(status().isOk());
		mvc.perform(get("/").session(teacher)).andExpect(redirectedUrl("/teacher/dashboard"));
		mvc.perform(get("/student/dashboard").session(teacher)).andExpect(status().isForbidden());

		var request = mvc.perform(get("/student/dashboard").session(student)).andReturn().getRequest();
		var token = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
		mvc.perform(post("/logout").session(student).param(token.getParameterName(), token.getToken()))
				.andExpect(redirectedUrl("/login?logout"));
		assertTrue(student.isInvalid());
		mvc.perform(get("/student/dashboard")).andExpect(status().isFound()).andExpect(redirectedUrl("/login"));
	}

	private MockHttpSession signIn(MockMvc mvc, String identifier, String dashboard) throws Exception {
		var session = new MockHttpSession();
		var login = mvc.perform(get("/login").session(session)).andReturn().getRequest();
		var token = (CsrfToken) login.getAttribute(CsrfToken.class.getName());
		var result = mvc.perform(post("/login").session(session).param(token.getParameterName(), token.getToken())
				.param("identifier", identifier).param("password", "password123"))
				.andExpect(status().isFound()).andExpect(redirectedUrl(dashboard)).andReturn();
		return (MockHttpSession) result.getRequest().getSession(false);
	}

	@Test
	void teacherDashboardShowsRanksAndOpensTheRosterLearningPath() throws Exception {
		var mvc = MockMvcBuilders.webAppContextSetup(webContext).addFilters(securityFilters).build();
		var teacherSession = signIn(mvc, "teacher@faheem.test", "/teacher/dashboard");
		var student = students.findByUsername("lina").orElseThrow();
		mvc.perform(get("/teacher/dashboard").session(teacherSession))
				.andExpect(status().isOk()).andExpect(model().attribute("leastFirst", true));
		mvc.perform(get("/teacher/students/{id}/learning-path", student.getId()).session(teacherSession))
				.andExpect(status().isOk()).andExpect(view().name("teacher-learning-path"));
	}

	@Test
	@Transactional
	void generatesTenQuestionAiDraftWithoutClientCountOrDifficulty() throws Exception {
		var student = students.findByUsername("lina").orElseThrow();
		var subject = student.getAssignedSubjects().getFirst();
		var topic = topics.findBySubjectIdOrderByIdAsc(subject.getId()).getFirst();
		var teacher = subject.getTeacher();
		curriculumFiles.save(new CurriculumFile(subject, "application/pdf", "%PDF- FAHEEM TEST".getBytes(US_ASCII)));
		var questions = IntStream.rangeClosed(1, 10).mapToObj(number -> Map.of(
				"question", "What is " + number + " plus one?", "a", "A choice", "b", "Another choice",
				"c", "Third choice", "d", "Fourth choice", "correct", "A", "explanation", "Test explanation"))
				.toList();
		var generated = new ObjectMapper().writeValueAsString(Map.of("summary", "Test curriculum", "questions", questions));
		when(gemini.respondJson(anyString(), argThat(contents -> contents.getFirst().parts().stream().anyMatch(
				part -> String.valueOf(part.get("text")).contains("Number of questions: 10"))), eq(6000)))
				.thenReturn(generated);

		var mvc = MockMvcBuilders.standaloneSetup(teacherAssessments).build();
		var request = post("/teacher/assessments/subject/{subjectId}/generate", subject.getId())
				.principal(() -> teacher.getEmail()).param("topicId", topic.getId().toString())
				.param("title", "Generated question-count test");
		var result = mvc.perform(request).andReturn();
		assertEquals(302, result.getResponse().getStatus(), () -> String.valueOf(result.getResolvedException()));
		String location = result.getResponse().getRedirectedUrl();
		assertTrue(location.matches("/teacher/assessments/\\d+"), location);
		Long draftId = Long.valueOf(location.substring(location.lastIndexOf('/') + 1));
		var draft = assessments.findByIdAndSubjectTeacherId(draftId, teacher.getId()).orElseThrow();
		assertTrue(draft.isAiGenerated() && !draft.isPublished());
		assertEquals(10, draft.getQuestions().size());

		String[] prompts = IntStream.rangeClosed(1, 10).mapToObj(index -> "Reviewed question " + index).toArray(String[]::new);
		String[] choices = java.util.Collections.nCopies(10, "Corrected choice").toArray(String[]::new);
		String[] letters = java.util.Collections.nCopies(10, "B").toArray(String[]::new);
		var review = post(location + "/publish").principal(() -> teacher.getEmail())
				.param("question", prompts).param("a", prompts).param("b", choices)
				.param("c", letters).param("d", "D one", "D two", "D three", "D four", "D five",
						"D six", "D seven", "D eight", "D nine", "D ten").param("correct", letters);
		mvc.perform(review).andExpect(status().isFound()).andExpect(redirectedUrl(location));
		assertTrue(!draft.isPublished());
		assertEquals("Corrected choice", draft.getQuestions().getFirst().getOptionB());
		assertEquals("B", draft.getQuestions().getFirst().getCorrectAnswer());
		mvc.perform(review.param("publish", "true")).andExpect(status().isOk())
				.andExpect(view().name("teacher-assessment-review"));
		assertTrue(!draft.isPublished());
		mvc.perform(review.param("confirmed", "true")).andExpect(status().isFound());
		entities.flush();
		entities.clear();
		var published = assessments.findByIdAndSubjectTeacherId(draftId, teacher.getId()).orElseThrow();
		assertTrue(published.isPublished());
		assertEquals("Reviewed question 1", published.getQuestions().getFirst().getQuestionText());
		assertEquals("B", published.getQuestions().getFirst().getCorrectAnswer());
	}

	@Test
	@Transactional
	void studentAssessmentAdvancesAndFinishesWithJson() throws Exception {
		var student = students.findByUsername("lina").orElseThrow();
		int startingXp = student.getTotalXp();
		var subject = student.getAssignedSubjects().getFirst();
		var topic = topics.findBySubjectIdOrderByIdAsc(subject.getId()).getFirst();
		var rows = IntStream.rangeClosed(1, 10)
				.mapToObj(index -> new DraftQuestion("AJAX question " + index, "One", "Two", "Three", "Four", "A", ""))
				.toList();
		var assessment = assessmentAuthoring.manual(subject.getTeacher().getId(), subject.getId(), topic.getId(), "AJAX test", rows);
		var mvc = MockMvcBuilders.webAppContextSetup(webContext).addFilters(securityFilters).build();
		var browser = signIn(mvc, "lina", "/student/dashboard");
		String sessionUrl = mvc.perform(get("/student/assessment/test/{id}", assessment.getId()).session(browser))
				.andExpect(status().isFound()).andReturn().getResponse().getRedirectedUrl();
		var page = mvc.perform(get(sessionUrl).session(browser)).andExpect(status().isOk()).andReturn();
		var csrf = (CsrfToken) page.getRequest().getAttribute(CsrfToken.class.getName());
		var json = new ObjectMapper();
		for (int index = 0; index < 10; index++) {
			var response = mvc.perform(post(sessionUrl + "/answer").session(browser)
					.header(csrf.getHeaderName(), csrf.getToken()).contentType(MediaType.APPLICATION_JSON)
					.content(json.writeValueAsString(Map.of("index", index, "answer", "A"))))
					.andExpect(status().isOk()).andReturn().getResponse();
			assertNull(response.getRedirectedUrl());
			var state = json.readTree(response.getContentAsString());
			if (index < 9) {
				var question = state.path("question");
				assertEquals(index + 1, question.path("index").asInt());
				assertEquals(4, question.path("choices").size());
				assertTrue(question.path("correctAnswer").isMissingNode());
			} else {
				assertEquals(100, state.path("outcome").path("score").asInt());
				assertEquals(50, state.path("outcome").path("xpEarned").asInt());
			}
		}
		mvc.perform(get(sessionUrl + "/state").session(browser)).andExpect(status().isOk());
		assertEquals(startingXp + 50, students.findById(student.getId()).orElseThrow().getTotalXp());
	}

	@Test
	@Transactional
	void manualAssessmentStartsWithOneQuestionAndRetainsItIfPublishedEarly() {
		var student = students.findByUsername("lina").orElseThrow();
		var subject = student.getAssignedSubjects().getFirst();
		var topic = topics.findBySubjectIdOrderByIdAsc(subject.getId()).getFirst();
		var auth = UsernamePasswordAuthenticationToken.unauthenticated(subject.getTeacher().getEmail(), null);
		var initial = new ExtendedModelMap();
		assertEquals("teacher-assessments", teacherAssessments.forms(subject.getId(), topic.getId(), auth, initial));
		assertEquals(topic.getId(), initial.get("selectedTopicId"));
		assertEquals(1, ((List<?>) initial.get("manualRows")).size());
		assertEquals(10, initial.get("questionLimit"));

		var posted = new MockHttpServletRequest();
		posted.setParameter("question", "Which number is prime?");
		posted.setParameter("a", "2");
		posted.setParameter("b", "4");
		posted.setParameter("c", "6");
		posted.setParameter("d", "8");
		posted.setParameter("correct", "A");
		var returned = new ExtendedModelMap();
		assertEquals("teacher-assessments", teacherAssessments.manual(subject.getId(), auth, topic.getId(),
				"Assessment draft", posted, returned, new RedirectAttributesModelMap()));
		assertEquals(List.of(new DraftQuestion("Which number is prime?", "2", "4", "6", "8", "A", "")),
				returned.get("manualRows"));
		assertTrue(returned.containsAttribute("error"));
	}

	@Test
	@Transactional
	void topStudentUsesRosterXpThenCompletedPracticeAndAssessments() {
		var lina = students.findByUsername("lina").orElseThrow();
		var teacher = lina.getTeachers().getFirst();
		lina.setTotalXp(300);
		students.findByUsername("omar").orElseThrow().setTotalXp(1000);

		var challenger = new Student();
		challenger.setFirstName("Active");
		challenger.setLastName("Student");
		challenger.setUsername("active-student");
		challenger.setPassword("unused-test-password");
		challenger.setTotalXp(300);
		challenger.getTeachers().add(teacher);
		students.save(challenger);

		var completed = LocalDateTime.of(2025, 11, 15, 10, 30);
		entities.persist(new PracticeActivity(lina, completed));
		entities.persist(new PracticeActivity(challenger, completed));
		var attempt = new QuizAttempt();
		attempt.setStudent(challenger);
		attempt.setSubject(lina.getAssignedSubjects().getFirst());
		attempt.setCompletedAt(completed);
		entities.persist(attempt);
		var auth = UsernamePasswordAuthenticationToken.unauthenticated(teacher.getEmail(), null);

		var tied = new ExtendedModelMap();
		teacherDashboard.teacherDashboard(auth, "lina", null, false, tied);
		var top = (StudentRepository.TopRosterStudent) tied.get("topStudent");
		assertEquals(challenger.getId(), top.getId());
		assertEquals(300, top.getTotalXp());
		assertEquals(2L, top.getActivityCount());

		var needsSupport = new ExtendedModelMap();
		teacherDashboard.teacherDashboard(auth, "", null, true, needsSupport);
		var ranked = ((List<?>) needsSupport.get("roster")).stream().map(TeacherDashboardStudent.class::cast).toList();
		assertEquals(List.of(lina.getId(), challenger.getId()),
				ranked.stream().filter(row -> row.getTotalXp() == 300).map(TeacherDashboardStudent::getId).toList());
		assertTrue(ranked.stream().noneMatch(row -> row.getTotalXp() == 1000));

		lina.setTotalXp(301);
		var higherXp = new ExtendedModelMap();
		teacherDashboard.teacherDashboard(auth, "", null, false, higherXp);
		assertEquals(lina.getId(), ((StudentRepository.TopRosterStudent) higherXp.get("topStudent")).getId());
	}

	@Test
	@Transactional
	void teacherDashboardShowsOwnedDraftsAndSearchesRosterWithLatestResults() {
		var lina = students.findByUsername("lina").orElseThrow();
		var omar = students.findByUsername("omar").orElseThrow();
		var subject = lina.getAssignedSubjects().getFirst();
		var otherSubject = lina.getAssignedSubjects().get(1);
		var draft = assessments.save(new Assessment(subject, "Review me", true, null, List.of()));
		var published = new Assessment(subject, "Already published", false, null, List.of());
		published.publish();
		assessments.save(published);
		assessments.save(new Assessment(omar.getAssignedSubjects().getFirst(), "Other teacher's draft",
				true, null, List.of()));

		var completed = LocalDateTime.of(2025, 11, 15, 10, 30);
		for (int score : List.of(65, 87, 93)) {
			var attempt = new QuizAttempt();
			attempt.setStudent(lina);
			attempt.setSubject(score == 93 ? otherSubject : subject);
			attempt.setScore(score);
			attempt.setCompletedAt(completed);
			entities.persist(attempt);
		}

		var auth = UsernamePasswordAuthenticationToken.unauthenticated(subject.getTeacher().getEmail(), null);
		var filtered = new ExtendedModelMap();
		assertEquals("teacherDashboard", teacherDashboard.teacherDashboard(auth, "  LINA ODEH  ", subject.getId(), false, filtered));
		assertEquals("Bashar Nowar", filtered.get("teacherDisplayName"));
		assertEquals(List.of(draft), filtered.get("drafts"));
		assertEquals(subject.getId(), filtered.get("selectedSubject"));
		var selectedRows = (List<?>) filtered.get("roster");
		assertEquals(1, selectedRows.size());
		var selected = (TeacherDashboardStudent) selectedRows.getFirst();
		assertEquals(lina.getId(), selected.getId());
		assertEquals(87, selected.getScore());
		assertEquals(completed, selected.getCompletedAt());

		var unfiltered = new ExtendedModelMap();
		teacherDashboard.teacherDashboard(auth, "lina", null, false, unfiltered);
		assertEquals(93, ((TeacherDashboardStudent) ((List<?>) unfiltered.get("roster")).getFirst()).getScore());

		var unrelated = new ExtendedModelMap();
		teacherDashboard.teacherDashboard(auth, "omar", null, false, unrelated);
		assertEquals(List.of(), unrelated.get("roster"));
	}

	@Test
	@Transactional
	void teacherCannotOpenProgressForStudentOutsideRoster() {
		var omar = students.findByUsername("omar").orElseThrow();
		var auth = UsernamePasswordAuthenticationToken.unauthenticated("teacher@faheem.test", null);
		var exception = assertThrows(ResponseStatusException.class,
				() -> dashboards.teacherPreview(omar.getId(), auth, null, new ExtendedModelMap()));
		assertEquals(404, exception.getStatusCode().value());
		var accountDetails = new ExtendedModelMap();
		assertEquals("teacher-student-details", teacherStudents.details(omar.getId(), auth, accountDetails));
		assertEquals(false, accountDetails.get("canViewProgress"));
	}

	@Test
	@Transactional
	void addingAndRemovingAStudentReturnsToTheRosterAndPreservesTheirOtherTeacher() {
		var student = students.findByUsername("omar").orElseThrow();
		var studentId = student.getId();
		var originalTeacherId = student.getTeachers().getFirst().getId();
		var subjectId = student.getAssignedSubjects().getFirst().getId();
		var auth = UsernamePasswordAuthenticationToken.unauthenticated("teacher@faheem.test", null);
		var addRedirect = new RedirectAttributesModelMap();
		assertEquals("redirect:/teacher/students#my-students",
				teacherStudents.addToRoster(studentId, auth, addRedirect));
		assertEquals("Student added to My students.", addRedirect.getFlashAttributes().get("status"));
		entities.flush();
		entities.clear();
		assertEquals("student-dashboard", dashboards.teacherPreview(studentId, auth, null, new ExtendedModelMap()));

		var removeRedirect = new RedirectAttributesModelMap();
		assertEquals("redirect:/teacher/dashboard#my-students",
				teacherStudents.removeFromRoster(studentId, auth, true, "omar", subjectId, true, removeRedirect));
		assertEquals("true", removeRedirect.get("leastFirst"));
		assertEquals("omar", removeRedirect.get("search"));
		assertEquals(subjectId.toString(), removeRedirect.get("subjectId"));
		entities.flush();
		entities.clear();
		assertThrows(ResponseStatusException.class,
				() -> dashboards.teacherPreview(studentId, auth, null, new ExtendedModelMap()));
		var reloaded = students.findByUsername("omar").orElseThrow();
		assertEquals(List.of(originalTeacherId), reloaded.getTeachers().stream().map(Teacher::getId).toList());
		assertEquals(subjectId, reloaded.getAssignedSubjects().getFirst().getId());
	}

	@Test
	@Transactional
	void dailyChallengeGradesOnceAndRejectsYesterdayAfterMidnight() {
		when(trivia.next()).thenReturn(Optional.of(new OpenTriviaService.TriviaQuestion(
				"Question from Open Trivia DB", List.of("A", "B", "C", "D"), 0)));
		int correctAnswers = 0;
		for (int choice = 0; choice < 4; choice++) {
			var student = new Student();
			student.setFirstName("Daily");
			student.setLastName("Challenger");
			student.setUsername("challenge-" + choice);
			student.setPassword("unused-test-password");
			students.save(student);
			var auth = UsernamePasswordAuthenticationToken.unauthenticated(new StudentPrincipal(student), null);
			var today = dashboards.dailyChallenge(auth);
			assertEquals(today.prompt(), dashboards.dailyChallenge(auth).prompt());
			assertEquals(4, today.choices().size());
			assertEquals("Question from Open Trivia DB", today.prompt());
			assertTrue(today.refreshAfterMs() > 0);
			String yesterday = LocalDate.parse(today.date()).minusDays(1).toString();
			assertNull(dashboards.answerDailyChallenge(auth, yesterday, choice).correct());

			var result = dashboards.answerDailyChallenge(auth, today.date(), choice);
			if (result.correct()) correctAnswers++;
			assertEquals(result.correct() ? 10 : 0, result.totalXp());
			assertEquals(1, result.streak());
			var repeated = dashboards.answerDailyChallenge(auth, today.date(), (choice + 1) % 4);
			assertEquals(result.correct(), repeated.correct());
			assertEquals(result.totalXp(), repeated.totalXp());
			entities.flush();
			entities.clear();
			assertEquals(result.totalXp(), dashboards.dailyChallenge(auth).totalXp());
			assertEquals(result.correct(), dashboards.dailyChallenge(auth).correct());
		}
		assertEquals(1, correctAnswers);
	}

	@Test
	@Transactional
	void dailyChallengeLoadsAnotherQuestionOnTheNextClassroomDay() {
		var student = students.findByUsername("lina").orElseThrow();
		when(trivia.next()).thenReturn(
				Optional.of(new OpenTriviaService.TriviaQuestion("First trivia", List.of("A", "B", "C", "D"), 0)),
				Optional.of(new OpenTriviaService.TriviaQuestion("Second trivia", List.of("E", "F", "G", "H"), 1)));
		LocalDate today = LocalDate.now(clock);
		var midnight = today.plusDays(1).atStartOfDay(clock.getZone()).toInstant();
		var first = new DailyChallengeService(students, dailyQuestions, trivia, activity, transactions,
				Clock.fixed(midnight.minusSeconds(1), clock.getZone()))
				.today(student.getId());
		var tomorrow = new DailyChallengeService(students, dailyQuestions, trivia, activity, transactions,
				Clock.fixed(midnight, clock.getZone()));
		var replaced = tomorrow.answer(student.getId(), first.date(), 0);
		assertEquals(LocalDate.parse(first.date()).plusDays(1).toString(), replaced.date());
		assertEquals("Second trivia", replaced.prompt());
		assertNull(replaced.correct());
		assertEquals(student.getTotalXp(), replaced.totalXp());
	}

	@Test
	@Transactional
	void streakCountsEachActiveDayOnceAndStopsAtAGap() {
		var student = students.findByUsername("lina").orElseThrow();
		LocalDate today = LocalDate.now(clock);
		entities.persist(new PracticeActivity(student, today.minusDays(2).atTime(10, 0)));
		entities.persist(new PracticeActivity(student, today.minusDays(2).atTime(11, 0)));
		entities.persist(new PracticeActivity(student, today.minusDays(4).atTime(10, 0)));
		var exam = new QuizAttempt();
		exam.setStudent(student);
		exam.setSubject(student.getAssignedSubjects().getFirst());
		exam.setCompletedAt(today.minusDays(1).atTime(12, 0));
		entities.persist(exam);
		assertEquals(2, activity.streak(student.getId()));
		student.recordDailyChallenge(today, false);
		assertEquals(3, activity.streak(student.getId()));
	}

	@Test
	@Transactional
	void teacherAssignsOrderedTopicsToOnlyTheChosenStudent() {
		var student = students.findByUsername("lina").orElseThrow();
		var other = students.findByUsername("omar").orElseThrow();
		var subject = student.getAssignedSubjects().getFirst();
		var teacher = subject.getTeacher();
		var available = topics.findBySubjectIdOrderByIdAsc(subject.getId());
		var topicIds = List.of(available.get(1).getId(), available.getFirst().getId());
		assertNull(learningPaths.overview(student.getId(), subject.getId()).path());
		learningPaths.assign(teacher.getId(), student.getId(), subject.getId(), topicIds);
		entities.flush();
		entities.clear();
		var path = learningPaths.overview(student.getId(), subject.getId()).path();
		assertEquals(topicIds, path.getItems().stream().map(step -> step.getTopic().getId()).toList());
		assertNull(learningPaths.overview(other.getId(), null).path());
		var otherTeacher = teachers.findByEmail("sara@faheem.test").orElseThrow();
		assertThrows(ResponseStatusException.class,
				() -> learningPaths.assign(otherTeacher.getId(), student.getId(), subject.getId(), topicIds));
	}

	@Test
	@Transactional
	void practiceUsesCurriculumLimitsTheSetAndDoesNotGradeATokenTwice() throws Exception {
		var student = students.findByUsername("lina").orElseThrow();
		int originalXp = student.getTotalXp();
		var subject = student.getAssignedSubjects().getFirst();
		var topic = topics.findBySubjectIdOrderByIdAsc(subject.getId()).getFirst();
		curriculumFiles.save(new CurriculumFile(subject, "application/pdf", "%PDF- Practice test".getBytes(US_ASCII)));
		var rows = IntStream.rangeClosed(1, 12).mapToObj(number -> Map.of(
				"question", "Topic question " + number, "a", "One", "b", "Two", "c", "Three",
				"d", "Four", "correct", "A", "explanation", "From the curriculum")).toList();
		when(gemini.configured()).thenReturn(true);
		when(gemini.respondJson(anyString(), argThat(contents -> contents.getFirst().parts().stream()
				.anyMatch(part -> part.containsKey("inlineData"))), eq(6000)))
				.thenReturn(new ObjectMapper().writeValueAsString(Map.of("questions", rows)));
		var auth = UsernamePasswordAuthenticationToken.unauthenticated(new StudentPrincipal(student), null);
		var session = new MockHttpSession();
		var request = "XMLHttpRequest";
		String firstToken = null;
		for (int index = 1; index <= 10; index++) {
			var current = new ExtendedModelMap();
			assertEquals("student-practice-panel", practice.next(topic.getId(), false, request, auth, session, current));
			assertEquals(index, current.get("questionNumber"));
			assertEquals(10, current.get("questionCount"));
			String token = (String) current.get("practiceToken");
			if (index == 1) firstToken = token;
			var feedback = new ExtendedModelMap();
			practice.answer(topic.getId(), token, 0, request, auth, session, feedback);
			assertEquals(true, feedback.get("correct"));
		}
		var finished = new ExtendedModelMap();
		practice.next(topic.getId(), false, request, auth, session, finished);
		assertEquals(true, finished.get("finished"));
		assertNull(finished.get("practice"));
		practice.answer(topic.getId(), firstToken, 0, request, auth, session, new ExtendedModelMap());
		assertEquals(originalXp + 50, student.getTotalXp());
	}

	@Test
	@Transactional
	void tutorReturnsJsonWithTheTypedMessageAndKeepsTheTurn() {
		var student = students.findByUsername("lina").orElseThrow();
		var topic = topics.findBySubjectIdOrderByIdAsc(student.getAssignedSubjects().getFirst().getId()).getFirst();
		var authentication = UsernamePasswordAuthenticationToken.unauthenticated(new StudentPrincipal(student), null);

		when(gemini.respond(anyString(), argThat(contents -> contents.getLast().parts().contains(GeminiClient.text("hi"))
				&& contents.getLast().parts().stream().anyMatch(part -> part.get("text").toString().contains(topic.getName()))),
				eq(1200))).thenReturn("Hello! Let's look at this topic.");

		var response = tutorController.sendMessage(authentication, topic.getId(), "hi");
		assertEquals(200, response.getStatusCode().value());
		assertEquals(new TutorController.ChatMessage("hi", "Hello! Let's look at this topic.", null), response.getBody());
		assertEquals("hi", tutor.history(student.getId(), topic.getId()).getFirst().getPrompt());
	}

	@Test
	@Transactional
	void dashboardAndTeacherDetailsLoadForStudentWithMultipleTeachers() {
		var student = students.findByUsername("lina").orElseThrow();
		var principal = new StudentPrincipal(student);
		var originalTeacher = teachers.findByEmail("teacher@faheem.test").orElseThrow();
		var secondTeacher = new Teacher();
		secondTeacher.setFirstName("Second");
		secondTeacher.setLastName("Teacher");
		secondTeacher.setEmail("second@faheem.test");
		secondTeacher.setPassword(originalTeacher.getPassword());
		student.getTeachers().add(teachers.save(secondTeacher));
		int subjectCount = student.getAssignedSubjects().size();
		entities.flush();
		// Reload through the same repository paths as the web requests.
		entities.clear();

		var studentAuth = UsernamePasswordAuthenticationToken.unauthenticated(principal, null);
		var teacherAuth = UsernamePasswordAuthenticationToken.unauthenticated(originalTeacher.getEmail(), null);
		var dashboard = new ExtendedModelMap();
		assertEquals("student-dashboard", dashboards.dashboard(studentAuth, null, dashboard));
		assertEquals(subjectCount, ((List<?>) dashboard.get("subjects")).size());

		var preview = new ExtendedModelMap();
		assertEquals("student-dashboard", dashboards.teacherPreview(student.getId(), teacherAuth, null, preview));
		assertEquals(true, preview.get("teacherPreview"));

		var details = new ExtendedModelMap();
		assertEquals("teacher-student-details", teacherStudents.details(student.getId(), teacherAuth, details));
		assertEquals(true, details.get("canViewProgress"));
		assertEquals(2, ((List<?>) details.get("studentTeachers")).size());
	}

	@Test
	@Transactional
	void savesCurriculumAtTheUploadLimit() {
		var teacher = teachers.findByEmail("teacher@faheem.test").orElseThrow();
		byte[] content = new byte[20 * 1024 * 1024];
		byte[] signature = "%PDF-".getBytes(US_ASCII);
		System.arraycopy(signature, 0, content, 0, signature.length);
		content[content.length - 1] = 42;
		var upload = new MockMultipartFile("curriculumFiles", "book.pdf", "application/pdf", content);
		Long subjectId = curriculum.create(teacher.getId(), "Curriculum storage fixture", "", List.of(upload)).getId();

		entities.flush();
		entities.clear();
		assertArrayEquals(content, curriculumFiles.findBySubjectIdOrderByIdAsc(subjectId).getFirst().getContent());
	}

	@Test
	@Transactional
	void tutorHistoryStoresLongUnicodeRepliesInFull() {
		var student = students.findByUsername("lina").orElseThrow();
		var topic = topics.findBySubjectIdOrderByIdAsc(student.getAssignedSubjects().getFirst().getId()).getFirst();
		String reply = "شرح خطوة بخطوة. ".repeat(4000);

		// The identity insert writes immediately, so verify the stored value through JDBC.
		turns.save(new TutorTurn(student, topic, "Explain the topic", reply));
		assertEquals(reply, jdbc.queryForObject(
				"select reply from tutor_turns where prompt = ?", String.class, "Explain the topic"));
		assertEquals(reply, tutor.history(student.getId(), topic.getId()).getFirst().getReply());
	}

	@Test
	@Transactional
	void tutorHidesAndPurgesExpiredHistory() {
		var student = students.findByUsername("lina").orElseThrow();
		var topic = topics.findBySubjectIdOrderByIdAsc(student.getAssignedSubjects().getFirst().getId()).getFirst();
		turns.save(new TutorTurn(student, topic, "expired prompt", "old reply"));
		turns.save(new TutorTurn(student, topic, "current prompt", "recent reply"));
		jdbc.update("update tutor_turns set created_at = ? where prompt = 'expired prompt'",
				OffsetDateTime.ofInstant(Instant.now().minus(4, ChronoUnit.DAYS), ZoneOffset.UTC));

		assertEquals(List.of("current prompt"), tutor.history(student.getId(), topic.getId()).stream()
				.map(TutorTurn::getPrompt).toList());
		tutor.purgeExpired();
		assertEquals(1, turns.count());
	}

}
