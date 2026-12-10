package com.axsos.faheem;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static java.nio.charset.StandardCharsets.US_ASCII;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Set;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.transaction.annotation.Transactional;

import com.axsos.faheem.models.TutorTurn;
import com.axsos.faheem.repositories.CurriculumFileRepository;
import com.axsos.faheem.repositories.StudentRepository;
import com.axsos.faheem.repositories.TeacherRepository;
import com.axsos.faheem.repositories.TopicRepository;
import com.axsos.faheem.repositories.TutorTurnRepository;
import com.axsos.faheem.services.TutorService;
import com.axsos.faheem.services.CurriculumService;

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

	@Test
	void contextLoads() {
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
		Long subjectId = curriculum.create(teacher.getId(), "Curriculum storage fixture", "", Set.of(), List.of(upload)).getId();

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
