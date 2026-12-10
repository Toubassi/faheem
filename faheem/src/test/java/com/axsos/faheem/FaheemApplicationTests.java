package com.axsos.faheem;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static java.nio.charset.StandardCharsets.US_ASCII;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.transaction.annotation.Transactional;

import com.axsos.faheem.controllers.StudentDashboardController;
import com.axsos.faheem.controllers.TeacherStudentController;
import com.axsos.faheem.controllers.TutorController;
import com.axsos.faheem.models.Difficulty;
import com.axsos.faheem.models.Teacher;
import com.axsos.faheem.models.TutorTurn;
import com.axsos.faheem.repositories.CurriculumFileRepository;
import com.axsos.faheem.repositories.StudentRepository;
import com.axsos.faheem.repositories.TeacherRepository;
import com.axsos.faheem.repositories.TopicRepository;
import com.axsos.faheem.repositories.TutorTurnRepository;
import com.axsos.faheem.services.TutorService;
import com.axsos.faheem.services.CurriculumService;
import com.axsos.faheem.services.GeminiClient;
import com.axsos.faheem.services.StudentPrincipal;

@SpringBootTest(properties = {
		"spring.datasource.url=jdbc:h2:mem:faheem_test;MODE=MySQL;DB_CLOSE_DELAY=-1",
		"spring.datasource.username=sa",
		"spring.datasource.password=",
		"spring.jpa.hibernate.ddl-auto=create-drop"
})
class FaheemApplicationTests {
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
	@Autowired TeacherStudentController teacherStudents;
	@Autowired TutorController tutorController;
	@MockitoBean GeminiClient gemini;

	@Test
	void contextLoads() {
	}

	@Test
	@Transactional
	void tutorReturnsJsonWithTheTypedMessageAndUsesTheUsername() {
		var student = students.findByUsername("lina").orElseThrow();
		var topic = topics.findBySubjectIdOrderByIdAsc(student.getAssignedSubjects().getFirst().getId()).getFirst();
		var authentication = UsernamePasswordAuthenticationToken.unauthenticated(new StudentPrincipal(student), null);

		// Gemini sees the topic and username as context, and only "hi" as the user turn.
		when(gemini.respond(argThat(instructions -> instructions.contains("Student username: lina")
						&& instructions.contains("Topic: " + topic.getName())),
				eq(List.of(GeminiClient.Content.user("hi"))), eq(1200))).thenReturn("Hi lina!");

		var response = tutorController.sendMessage(authentication, topic.getId(), "hi");
		assertEquals(200, response.getStatusCode().value());
		assertEquals(java.util.Map.of("prompt", "hi", "reply", "Hi lina!"), response.getBody());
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
		Long subjectId = curriculum.create(teacher.getId(), "Curriculum storage fixture", "", "", List.of(upload)).getId();

		entities.flush();
		entities.clear();
		assertArrayEquals(content, curriculumFiles.findBySubjectIdOrderByIdAsc(subjectId).getFirst().getContent());
		// A subject can start without topics, then accept a teacher's own topic name.
		assertEquals(List.of(), topics.findBySubjectIdOrderByIdAsc(subjectId));
		curriculum.addTopic(teacher.getId(), subjectId, "Reading a bus timetable", "", Difficulty.BEGINNER);
		assertEquals("Reading a bus timetable", topics.findBySubjectIdOrderByIdAsc(subjectId).getFirst().getName());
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
