package com.axsos.faheem;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import com.axsos.faheem.repositories.StudentRepository;

// Roles: each person lands on their own dashboard and is kept out of the others.
class RoleAccessTests extends FaheemTestSupport {

	@Autowired StudentRepository studentRepo;

	@Test
	void signedOutVisitorsAreSentToTheLoginPage() throws Exception {
		for (String page : new String[] {"/student/dashboard", "/teacher/dashboard", "/admin", "/teacher/assessments"}) {
			mvc.perform(get(page)).andExpect(status().isFound()).andExpect(redirectedUrl("/login"));
		}
		mvc.perform(get("/login")).andExpect(status().isOk());
	}

	@Test
	void everyRoleLandsOnItsOwnDashboard() throws Exception {
		var student = signIn("lina", "/student/dashboard");
		var teacher = signIn("teacher@faheem.test", "/teacher/dashboard");
		var admin = signIn(ADMIN_EMAIL, ADMIN_PASSWORD, "/admin");

		mvc.perform(get("/student/dashboard").session(student)).andExpect(view().name("student-dashboard"));
		mvc.perform(get("/teacher/dashboard").session(teacher)).andExpect(view().name("teacherDashboard"));
		mvc.perform(get("/admin").session(admin)).andExpect(status().isOk());

		// "/" and "/login" send a signed-in person back to their dashboard
		mvc.perform(get("/").session(teacher)).andExpect(redirectedUrl("/teacher/dashboard"));
		mvc.perform(get("/login").session(student)).andExpect(redirectedUrl("/student/dashboard"));
	}

	@Test
	void wrongPasswordStaysOnTheLoginPage() throws Exception {
		var session = new org.springframework.mock.web.MockHttpSession();
		mvc.perform(form("/login", session).param("identifier", "lina").param("password", "wrong-password"))
				.andExpect(status().isFound()).andExpect(redirectedUrl("/login?error"));
	}

	@Test
	void eachRoleIsKeptOutOfTheOtherRolesPages() throws Exception {
		var student = signIn("lina", "/student/dashboard");
		var teacher = signIn("teacher@faheem.test", "/teacher/dashboard");
		var admin = signIn(ADMIN_EMAIL, ADMIN_PASSWORD, "/admin");

		mvc.perform(get("/teacher/dashboard").session(student)).andExpect(status().isForbidden());
		mvc.perform(get("/admin").session(student)).andExpect(status().isForbidden());
		mvc.perform(get("/student/dashboard").session(teacher)).andExpect(status().isForbidden());
		mvc.perform(get("/admin/teachers").session(teacher)).andExpect(status().isForbidden());
		mvc.perform(get("/teacher/dashboard").session(admin)).andExpect(status().isForbidden());
		mvc.perform(get("/student/dashboard").session(admin)).andExpect(status().isForbidden());
		mvc.perform(get("/admin/dashboard").session(admin)).andExpect(status().isForbidden());
		mvc.perform(get("/admin/data").param("dataset", "STUDENTS").session(admin)).andExpect(status().isForbidden());

		// Every teacher GET page, found from the controllers, is closed to a student.
		var mappings = webContext.getBean("requestMappingHandlerMapping", RequestMappingHandlerMapping.class);
		var teacherPages = mappings.getHandlerMethods().keySet().stream()
				.filter(mapping -> mapping.getMethodsCondition().getMethods().contains(RequestMethod.GET))
				.flatMap(mapping -> mapping.getPatternValues().stream())
				.filter(path -> path.startsWith("/teacher/"))
				.map(path -> path.replaceAll("\\{[^/]+}", "1"))
				.toList();
		assertFalse(teacherPages.isEmpty());
		for (String page : teacherPages) {
			mvc.perform(get(page).session(student)).andExpect(status().isForbidden());
		}
	}

	@Test
	void aTeacherOnlyReachesTheirOwnStudents() throws Exception {
		var bashar = signIn("teacher@faheem.test", "/teacher/dashboard");
		Long lina = studentRepo.findByUsername("lina").orElseThrow().getId();
		Long omar = studentRepo.findByUsername("omar").orElseThrow().getId();   // Sara's student

		mvc.perform(get("/teacher/students/" + lina).session(bashar))
				.andExpect(status().isOk()).andExpect(view().name("teacher-student-details"));
		mvc.perform(get("/teacher/students/" + omar).session(bashar)).andExpect(status().isNotFound());
		mvc.perform(form("/teacher/students/" + omar + "/delete", bashar)).andExpect(status().isNotFound());
	}

	@Test
	void aDisabledTeacherCanNoLongerSignIn() throws Exception {
		var admin = signIn(ADMIN_EMAIL, ADMIN_PASSWORD, "/admin");
		var teacherRepo = webContext.getBean(com.axsos.faheem.repositories.TeacherRepository.class);
		Long sara = teacherRepo.findByEmail("sara@faheem.test").orElseThrow().getId();

		mvc.perform(form("/admin/teachers/" + sara + "/disable", admin)).andExpect(status().isFound());
		var session = new org.springframework.mock.web.MockHttpSession();
		mvc.perform(form("/login", session).param("identifier", "sara@faheem.test").param("password", PASSWORD))
				.andExpect(redirectedUrl("/login?error"));

		mvc.perform(form("/admin/teachers/" + sara + "/enable", admin)).andExpect(status().isFound());
		signIn("sara@faheem.test", "/teacher/dashboard");
	}
}
