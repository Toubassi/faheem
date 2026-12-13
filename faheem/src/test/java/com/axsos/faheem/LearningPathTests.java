package com.axsos.faheem;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.axsos.faheem.models.LearningPath;
import com.axsos.faheem.models.Subject;
import com.axsos.faheem.repositories.LearningPathRepository;
import com.axsos.faheem.repositories.StudentRepository;
import com.axsos.faheem.repositories.SubjectRepository;
import com.axsos.faheem.repositories.TeacherRepository;
import com.axsos.faheem.services.LearningPathService;

// A teacher builds a learning path from one or more of their own subjects.
class LearningPathTests extends FaheemTestSupport {

	@Autowired StudentRepository studentRepo;
	@Autowired TeacherRepository teacherRepo;
	@Autowired SubjectRepository subjectRepo;
	@Autowired LearningPathRepository learningPathRepo;
	@Autowired LearningPathService learningPathService;
	@Autowired PlatformTransactionManager transactions;

	@Test
	void theFormOrderIsReadFromThePositionsTheTeacherTyped() {
		assertEquals(List.of(7L, 3L, 5L),
				learningPathService.orderFromForm(Map.of("step_3", "2", "step_5", "3", "step_7", "1", "step_9", "", "studentId", "4")));
		assertThrows(IllegalArgumentException.class,
				() -> learningPathService.orderFromForm(Map.of("step_3", "1", "step_5", "1")));
		assertThrows(IllegalArgumentException.class,
				() -> learningPathService.orderFromForm(Map.of("step_3", "first")));
	}

	@Test
	void aTeacherSavesEditsAndDeletesAPathForTheirStudent() throws Exception {
		var bashar = signIn("teacher@faheem.test", "/teacher/dashboard");
		var sara = signIn("sara@faheem.test", "/teacher/dashboard");
		Long lina = studentRepo.findByUsername("lina").orElseThrow().getId();
		Long basharId = teacherRepo.findByEmail("teacher@faheem.test").orElseThrow().getId();
		Long saraId = teacherRepo.findByEmail("sara@faheem.test").orElseThrow().getId();
		Long maths = subject(basharId, "Mathematics");
		Long english = subject(basharId, "English");
		Long physics = subject(basharId, "Physics");
		Long chemistry = subject(saraId, "Chemistry");

		mvc.perform(get("/teacher/learning-paths").param("studentId", lina.toString()).session(bashar))
				.andExpect(view().name("teacher-learning-paths")).andExpect(model().attributeExists("subjects"));

		// Two subjects, English first.
		mvc.perform(form("/teacher/learning-paths", bashar).param("studentId", lina.toString())
						.param("step_" + english, "1").param("step_" + maths, "2").param("step_" + physics, ""))
				.andExpect(flash().attributeExists("status"));
		assertEquals(List.of(english, maths), steps(lina, basharId));

		// Edit: three subjects in a new order - still one path, not a second one.
		mvc.perform(form("/teacher/learning-paths", bashar).param("studentId", lina.toString())
						.param("step_" + physics, "1").param("step_" + english, "2").param("step_" + maths, "3"))
				.andExpect(flash().attributeExists("status"));
		assertEquals(List.of(physics, english, maths), steps(lina, basharId));
		assertEquals(1, learningPathService.pathsByTeacher(basharId).stream()
				.filter(path -> path.getStudent().getId().equals(lina)).count());

		// Refused: no subject, the same position twice, someone else's subject.
		mvc.perform(form("/teacher/learning-paths", bashar).param("studentId", lina.toString()))
				.andExpect(flash().attributeExists("error"));
		mvc.perform(form("/teacher/learning-paths", bashar).param("studentId", lina.toString())
						.param("step_" + maths, "1").param("step_" + english, "1"))
				.andExpect(flash().attributeExists("error"));
		mvc.perform(form("/teacher/learning-paths", bashar).param("studentId", lina.toString())
						.param("step_" + chemistry, "1"))
				.andExpect(flash().attributeExists("error"));
		assertEquals(List.of(physics, english, maths), steps(lina, basharId));

		// Sara does not teach Lina, so she cannot give her a path.
		mvc.perform(form("/teacher/learning-paths", sara).param("studentId", lina.toString())
				.param("step_" + chemistry, "1")).andExpect(status().isNotFound());

		// The student sees the path.
		var student = signIn("lina", "/student/dashboard");
		mvc.perform(get("/student/learning-path").session(student))
				.andExpect(view().name("student-learning-path")).andExpect(model().attributeExists("steps"));

		// Only its own teacher can delete it.
		Long pathId = learningPathService.pathFor(basharId, lina).getId();
		mvc.perform(form("/teacher/learning-paths/" + pathId + "/delete", sara)).andExpect(status().isNotFound());
		mvc.perform(form("/teacher/learning-paths/" + pathId + "/delete", bashar))
				.andExpect(flash().attributeExists("status"));
		assertFalse(learningPathRepo.findById(pathId).isPresent());
	}

	private Long subject(Long teacherId, String name) {
		return subjectRepo.findByTeacherIdOrderByNameAsc(teacherId).stream()
				.filter(subject -> subject.getName().equals(name)).map(Subject::getId).findFirst().orElseThrow();
	}

	// The subject ids of the path's steps, in order (items load lazily, hence the transaction).
	private List<Long> steps(Long studentId, Long teacherId) {
		return new TransactionTemplate(transactions).execute(status -> {
			LearningPath path = learningPathService.pathFor(teacherId, studentId);
			return path.getItems().stream()
					.sorted(java.util.Comparator.comparing(item -> item.getOrderNumber()))
					.map(item -> item.getSubject().getId()).toList();
		});
	}
}
