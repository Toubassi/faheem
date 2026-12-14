package com.axsos.faheem.config;

import jakarta.servlet.DispatcherType;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationTrustResolverImpl;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandlerImpl;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.context.DelegatingSecurityContextRepository;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.RequestAttributeSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.AndRequestMatcher;
import org.springframework.security.web.util.matcher.AnyRequestMatcher;
import org.springframework.security.web.util.matcher.DispatcherTypeRequestMatcher;
import org.springframework.security.web.util.matcher.OrRequestMatcher;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
	public static final String VERIFIED_ADMIN = "VERIFIED_ADMIN";

	@Bean
	public SecurityContextRepository securityContextRepository() {
		return new DelegatingSecurityContextRepository(new RequestAttributeSecurityContextRepository(),
				new HttpSessionSecurityContextRepository());
	}

	// Used later to hash passwords when we save a Student / Teacher.
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public AuthenticationSuccessHandler loginSuccessHandler() {
		return (request, response, authentication) ->
				response.sendRedirect(request.getContextPath() + homePath(authentication));
	}

	public static String homePath(Authentication authentication) {
		if (authentication != null && authentication.isAuthenticated()) {
			for (var authority : authentication.getAuthorities()) {
				if ("ROLE_ADMIN".equals(authority.getAuthority())) return "/admin";
				if ("ROLE_TEACHER".equals(authority.getAuthority())) return "/teacher/dashboard";
				if ("ROLE_STUDENT".equals(authority.getAuthority())) return "/student/dashboard";
			}
		}
		return "/login";
	}

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http,
			AuthenticationSuccessHandler loginSuccessHandler, SecurityContextRepository contexts) throws Exception {
		var paths = PathPatternRequestMatcher.withDefaults();
		var teacherPages = paths.matcher("/teacher/**");
		var studentPages = paths.matcher("/student/**");
		var adminPages = paths.matcher("/admin/**");
		var verifiedAdminPages = new OrRequestMatcher(paths.matcher("/admin/dashboard"), paths.matcher("/admin/data"),
				paths.matcher("/admin/cash"), paths.matcher("/admin/curriculum/**"),
				paths.matcher("/admin/reports/**"), paths.matcher("/admin/errors/**"));
		var adminSignIn = new OrRequestMatcher(paths.matcher("/admin/login"), paths.matcher("/admin/verify"));
		var privatePages = new OrRequestMatcher(teacherPages, studentPages, adminPages);
		var viewForward = new AndRequestMatcher(new DispatcherTypeRequestMatcher(DispatcherType.FORWARD),
				paths.matcher("/WEB-INF/**"));
		var trust = new AuthenticationTrustResolverImpl();
		var forbidden = new AccessDeniedHandlerImpl();

		http
			.securityContext(context -> context.securityContextRepository(contexts))
			.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
			.exceptionHandling(exceptions -> exceptions
				.defaultAuthenticationEntryPointFor(new LoginUrlAuthenticationEntryPoint("/admin/login"), verifiedAdminPages)
				.defaultAuthenticationEntryPointFor(new LoginUrlAuthenticationEntryPoint("/login"), AnyRequestMatcher.INSTANCE)
				.accessDeniedHandler((request, response, denied) -> {
				// A request with an expired session can reach CSRF before the role check.
				if (privatePages.matches(request) && !adminSignIn.matches(request)
						&& !trust.isAuthenticated(SecurityContextHolder.getContext().getAuthentication())) {
					response.sendRedirect(request.getContextPath()
							+ (verifiedAdminPages.matches(request) ? "/admin/login" : "/login"));
				} else {
					forbidden.handle(request, response, denied);
				}
			}))
			.authorizeHttpRequests(auth -> auth
				// JSP rendering uses a forward. Controller forwards still need session and role checks.
				.requestMatchers(viewForward).permitAll()
				.requestMatchers(adminSignIn).permitAll()
				.requestMatchers("/", "/login", "/error",
				                 "/css/**", "/js/**", "/images/**").permitAll()
				// Registration is closed: GET only shows "ask your admin". There is
				// no POST /register any more, and it is not public either.
				.requestMatchers(HttpMethod.GET, "/register").permitAll()
				.requestMatchers(teacherPages).hasRole("TEACHER")
				.requestMatchers(studentPages).hasRole("STUDENT")
				.requestMatchers(verifiedAdminPages).hasAuthority(VERIFIED_ADMIN)
				// admins sign in on the same /login page; FaheemUserDetailsService gives them ROLE_ADMIN
				.requestMatchers(adminPages).hasRole("ADMIN")
				.anyRequest().authenticated()
			)
			.formLogin(form -> form
				.loginPage("/login")
				.loginProcessingUrl("/login")
				// must match the input's name= in auth-book.jsp
				.usernameParameter("identifier")   // the single field: email OR username
				.passwordParameter("password")
				.successHandler(loginSuccessHandler)
				.failureUrl("/login?error")
				.permitAll()
			)
			.logout(logout -> logout
				.logoutUrl("/logout")
				// plain /login: no "You have been signed out." message any more
				.logoutSuccessUrl("/login")
				.permitAll()
			);

		return http.build();
	}
}
