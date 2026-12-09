package com.axsos.faheem.services;

import java.util.List;
import java.util.Locale;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.axsos.faheem.models.Student;
import com.axsos.faheem.models.Teacher;
import com.axsos.faheem.repositories.StudentRepository;
import com.axsos.faheem.repositories.TeacherRepository;

/**
 * One login form for everyone.
 * If what was typed looks like an email we look in teachers,
 * otherwise we look in students. The role is decided by which
 * table the account was found in, so nobody picks it themselves.
 */
@Service
public class FaheemUserDetailsService implements UserDetailsService {

	private final TeacherRepository teacherRepository;
	private final StudentRepository studentRepository;

	public FaheemUserDetailsService(TeacherRepository teacherRepository,
	                                StudentRepository studentRepository) {
		this.teacherRepository = teacherRepository;
		this.studentRepository = studentRepository;
	}

	@Override
	public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {
		String normalizedLogin = login == null ? "" : login.trim();

		if (normalizedLogin.contains("@")) {
			Teacher teacher = teacherRepository.findByEmail(normalizedLogin.toLowerCase(Locale.ROOT))
				.orElseThrow(() -> new UsernameNotFoundException("No teacher with that email"));

			return org.springframework.security.core.userdetails.User
				.withUsername(teacher.getEmail())
				.password(teacher.getPassword())
				.authorities(List.of(new SimpleGrantedAuthority("ROLE_TEACHER")))
				.build();
		}

		Student student = studentRepository.findByUsername(normalizedLogin)
			.orElseThrow(() -> new UsernameNotFoundException("No student with that username"));

		return org.springframework.security.core.userdetails.User
			.withUsername(student.getUsername())
			.password(student.getPassword())
			.authorities(List.of(new SimpleGrantedAuthority("ROLE_STUDENT")))
			.build();
	}
}
