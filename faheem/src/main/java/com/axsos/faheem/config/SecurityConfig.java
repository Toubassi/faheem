package com.axsos.faheem.config;

import jakarta.servlet.DispatcherType;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

	// Used later to hash passwords when we save a Student / Teacher.
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public AuthenticationSuccessHandler loginSuccessHandler() {
		return (request, response, authentication) -> {
			boolean isTeacher = authentication.getAuthorities().stream()
					.anyMatch(authority -> authority.getAuthority().equals("ROLE_TEACHER"));
			String destination = isTeacher ? "/teacher/dashboard" : "/student/dashboard";
			response.sendRedirect(request.getContextPath() + destination);
		};
	}

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http,
			AuthenticationSuccessHandler loginSuccessHandler) throws Exception {
		http
			.authorizeHttpRequests(auth -> auth
				// OUTSIDE BASICS: the dispatcherTypeMatchers line below.
				//
				// The bug it fixes: when a controller returns "auth-book",
				// Spring does not send a new request to the browser - it
				// FORWARDS internally to /WEB-INF/auth-book.jsp. This version
				// of Spring Security authorizes that forward as if it were a
				// fresh request from outside, finds nobody signed in, and
				// redirects to /login... which forwards again. Endless loop,
				// which is the ERR_TOO_MANY_REDIRECTS we were stuck on.
				//
				// This line says: do not authorize internal FORWARD or ERROR
				// dispatches at all, only real requests from the browser. It
				// is the documented fix and replaces an earlier workaround
				// that permitted "/WEB-INF/**" by path.
				.dispatcherTypeMatchers(DispatcherType.FORWARD, DispatcherType.ERROR).permitAll()
				.requestMatchers("/", "/login", "/register", "/error",
				                 "/css/**", "/js/**", "/images/**").permitAll()
				.requestMatchers("/teacher/**").hasRole("TEACHER")
				.requestMatchers("/student/**").hasRole("STUDENT")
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
				.logoutSuccessUrl("/login?logout")
				.permitAll()
			);

		return http.build();
	}
}
