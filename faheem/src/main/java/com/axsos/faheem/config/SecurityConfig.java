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
			String destination = isTeacher ? "/teacher/students" : "/student/dashboard";
			response.sendRedirect(request.getContextPath() + destination);
		};
	}

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http,
			AuthenticationSuccessHandler loginSuccessHandler) throws Exception {
		http
			.authorizeHttpRequests(auth -> auth
				// OUTSIDE BASICS: "/WEB-INF/**" below.
				// When a controller returns "login", Spring forwards internally to
				// /WEB-INF/login.jsp. This version of Spring Security checks that
				// forward as if it were a new request, so the JSP path itself has to
				// be allowed - otherwise it is denied and redirected back to /login,
				// which forwards again: an endless redirect loop.
				// It is safe: Tomcat never serves /WEB-INF to a browser directly.
				.requestMatchers("/", "/login", "/register", "/error",
				                 "/WEB-INF/**",
				                 "/css/**", "/js/**", "/images/**").permitAll()
				.requestMatchers("/teacher/**").hasRole("TEACHER")
				.requestMatchers("/student/**").hasRole("STUDENT")
				.anyRequest().authenticated()
			)
			.formLogin(form -> form
				.loginPage("/login")
				.loginProcessingUrl("/login")
				.usernameParameter("login")   // the single field: email OR username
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
