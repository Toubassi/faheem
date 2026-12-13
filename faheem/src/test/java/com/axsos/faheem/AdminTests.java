package com.axsos.faheem;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.axsos.faheem.repositories.StudentRepository;
import com.axsos.faheem.repositories.TeacherRepository;

// The admin creates and deletes accounts; deletes that would lose data are refused.
class AdminTests extends FaheemTestSupport {

	@Autowired TeacherRepository teacherRepo;
	@Autowired StudentRepository studentRepo;

	@Test
	void adminPagesOpen() throws Exception {
		var admin = signIn(ADMIN_EMAIL, ADMIN_PASSWORD, "/admin");
		for (String page : new String[] {"/admin", "/admin/teachers", "/admin/students", "/admin/schools", "/admin/revenue", "/admin/admins"}) {
			mvc.perform(get(page).session(admin)).andExpect(status().isOk());
		}
		Long lina = studentRepo.findByUsername("lina").orElseThrow().getId();
		mvc.perform(get("/admin/students/" + lina).session(admin)).andExpect(view().name("admin-student"));
	}

	@Test
	void adminThemeFollowsTheSessionAcrossPages() throws Exception {
		var admin = signIn(ADMIN_EMAIL, ADMIN_PASSWORD, "/admin");
		mvc.perform(form("/admin/theme", admin).param("theme", "light").param("back", "/admin/schools"))
				.andExpect(redirectedUrl("/admin/schools"));
		mvc.perform(get("/admin/schools").session(admin)).andExpect(model().attribute("currentTheme", "light"));
		mvc.perform(get("/admin").session(admin)).andExpect(model().attribute("currentTheme", "light"));
		mvc.perform(form("/admin/theme", admin).param("theme", "dark").param("back", "//example.test"))
				.andExpect(redirectedUrl("/admin"));
		mvc.perform(get("/admin").session(admin)).andExpect(model().attribute("currentTheme", "dark"));
	}

	@Test
	void adminCreatesAndDeletesATeacher() throws Exception {
		var admin = signIn(ADMIN_EMAIL, ADMIN_PASSWORD, "/admin");
		mvc.perform(form("/admin/teachers", admin).param("firstName", "Rana").param("lastName", "Saleh")
						.param("email", "rana@faheem.test").param("password", PASSWORD).param("confirmPassword", PASSWORD))
				.andExpect(redirectedUrl("/admin/teachers"));
		Long rana = teacherRepo.findByEmail("rana@faheem.test").orElseThrow().getId();
		signIn("rana@faheem.test", "/teacher/dashboard");

		mvc.perform(form("/admin/teachers/" + rana + "/delete", admin)).andExpect(flash().attributeExists("status"));
		assertFalse(teacherRepo.findById(rana).isPresent());
	}

	@Test
	void aTeacherWhoStillOwnsSubjectsIsNotDeleted() throws Exception {
		var admin = signIn(ADMIN_EMAIL, ADMIN_PASSWORD, "/admin");
		Long bashar = teacherRepo.findByEmail("teacher@faheem.test").orElseThrow().getId();
		mvc.perform(form("/admin/teachers/" + bashar + "/delete", admin)).andExpect(flash().attributeExists("error"));
		assertTrue(teacherRepo.findById(bashar).isPresent());
	}

	@Test
	void adminCreatesAndDeletesAStudent() throws Exception {
		var admin = signIn(ADMIN_EMAIL, ADMIN_PASSWORD, "/admin");
		Long sara = teacherRepo.findByEmail("sara@faheem.test").orElseThrow().getId();
		mvc.perform(form("/admin/students", admin).param("firstName", "Yara").param("lastName", "Nasser")
						.param("username", "yara").param("password", PASSWORD).param("teacherIds", sara.toString()))
				.andExpect(redirectedUrl("/admin/students"));
		Long yara = studentRepo.findByUsername("yara").orElseThrow().getId();
		signIn("yara", "/student/dashboard");

		mvc.perform(form("/admin/students/" + yara + "/delete", admin)).andExpect(redirectedUrl("/admin/students"));
		assertFalse(studentRepo.findById(yara).isPresent());
	}
}
