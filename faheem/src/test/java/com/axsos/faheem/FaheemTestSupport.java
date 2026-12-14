package com.axsos.faheem;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

/*
 * Shared setup for the tests.
 *
 * - The tests use an in-memory H2 database, never the real MySQL one:
 *   create-drop builds the tables at start and throws them away at the end.
 *   DataSeeder fills it with the usual test accounts (Bashar, Sara, Lina, Omar).
 * - FAHEEM_ADMIN_PASSWORD is a made-up test value, only so AdminSeeder
 *   creates the three starting admins inside this throw-away database.
 *
 * OUTSIDE THE BASICS:
 * - MockMvc sends requests to the controllers without starting a server.
 *   addFilters(securityFilters) runs Spring Security too, so the role
 *   checks and the CSRF token are tested for real.
 * - MockMvc does not draw JSPs: a test sees the view name and the model,
 *   not the HTML.
 */
@SpringBootTest(classes = FaheemApplication.class, properties = {
		"spring.datasource.url=jdbc:h2:mem:faheem_test;MODE=MySQL;DB_CLOSE_DELAY=-1",
		"spring.datasource.username=sa",
		"spring.datasource.password=",
		"spring.jpa.hibernate.ddl-auto=create-drop",
		"spring.jpa.show-sql=false",
		"FAHEEM_ADMIN_PASSWORD=test-admin-pass",
		"GEMINI_API_KEY="
})
abstract class FaheemTestSupport {

	static final String PASSWORD = "password123";
	static final String ADMIN_EMAIL = "emil@faheem.com";
	static final String ADMIN_PASSWORD = "test-admin-pass";

	@Autowired WebApplicationContext webContext;
	@Autowired FilterChainProxy securityFilters;

	MockMvc mvc;

	@BeforeEach
	void buildMockMvc() {
		mvc = MockMvcBuilders.webAppContextSetup(webContext).addFilters(securityFilters).build();
	}

	// Signs in through the real login form and checks the dashboard it lands on.
	MockHttpSession signIn(String identifier, String password, String dashboard) throws Exception {
		var session = new MockHttpSession();
		var login = mvc.perform(get("/login").session(session)).andReturn().getRequest();
		var token = (CsrfToken) login.getAttribute(CsrfToken.class.getName());
		var result = mvc.perform(post("/login").session(session)
						.param(token.getParameterName(), token.getToken())
						.param("identifier", identifier).param("password", password))
				.andExpect(status().isFound()).andExpect(redirectedUrl(dashboard)).andReturn();
		return (MockHttpSession) result.getRequest().getSession(false);
	}

	MockHttpSession signIn(String identifier, String dashboard) throws Exception {
		return signIn(identifier, PASSWORD, dashboard);
	}

	// A POST with the session's CSRF token, like a real form sends it.
	MockHttpServletRequestBuilder form(String url, MockHttpSession session) throws Exception {
		var request = mvc.perform(get("/login").session(session)).andReturn().getRequest();
		var token = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
		return post(url).session(session).param(token.getParameterName(), token.getToken());
	}
}
