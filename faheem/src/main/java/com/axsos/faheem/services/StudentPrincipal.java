package com.axsos.faheem.services;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.Authentication;
import org.springframework.web.server.ResponseStatusException;

import com.axsos.faheem.models.Student;

public final class StudentPrincipal extends User {
	private final Long studentId;

	public StudentPrincipal(Student student) {
		super(student.getUsername(), student.getPassword(), List.of(new SimpleGrantedAuthority("ROLE_STUDENT")));
		this.studentId = student.getId();
	}

	public static Long idOf(Authentication authentication) {
		if (authentication != null && authentication.getPrincipal() instanceof StudentPrincipal student) {
			return student.studentId;
		}
		throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please sign in again.");
	}
}
