package com.axsos.faheem.config;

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

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	/**
	 * After a successful login, send teachers and students to different dashboards.
	 * The role came from which table the account was found in.
	 */
	@Bean
	public AuthenticationSuccessHandler loginSuccessHandler() {
		return (request, response, authentication) -> {
			boolean isTeacher = authentication.getAuthorities().stream()
				.anyMatch(a -> a.getAuthority().equals("ROLE_TEACHER"));
			response.sendRedirect(isTeacher ? "/teacher/dashboard" : "/student/dashboard");
		};
	}

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http,
	                                               AuthenticationSuccessHandler loginSuccessHandler)
			throws Exception {

		http
			.authorizeHttpRequests(auth -> auth
				.requestMatchers("/", "/login", "/css/**", "/js/**", "/images/**").permitAll()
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
