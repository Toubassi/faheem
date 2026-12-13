package com.axsos.faheem.services;

import com.axsos.faheem.config.StudentPrincipal;

import java.util.List;
import java.util.Locale;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.axsos.faheem.models.Admin;
import com.axsos.faheem.models.Student;
import com.axsos.faheem.models.Teacher;
import com.axsos.faheem.repositories.AdminRepository;
import com.axsos.faheem.repositories.StudentRepository;
import com.axsos.faheem.repositories.TeacherRepository;

/**
 * One login form for everyone.
 * If what was typed looks like an email we look in admins, then in
 * teachers; otherwise we look in students. The role is decided by which
 * table the account was found in, so nobody picks it themselves.
 */
@Service
public class FaheemUserDetailsService implements UserDetailsService {

	private final AdminRepository adminRepo;
	private final TeacherRepository teacherRepo;
	private final StudentRepository studentRepo;

	public FaheemUserDetailsService(AdminRepository adminRepo,
	                                TeacherRepository teacherRepo,
	                                StudentRepository studentRepo) {
		this.adminRepo = adminRepo;
		this.teacherRepo = teacherRepo;
		this.studentRepo = studentRepo;
	}

	@Override
	public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {
		String normalizedLogin = login == null ? "" : login.trim();

		if (normalizedLogin.contains("@")) {
			String email = normalizedLogin.toLowerCase(Locale.ROOT);

			// An email is never both an admin and a teacher: creating either
			// one refuses an email the other already uses.
			Admin admin = adminRepo.findByEmail(email).orElse(null);
			if (admin != null) {
				return org.springframework.security.core.userdetails.User
					.withUsername(admin.getEmail())
					.password(admin.getPassword())
					.authorities(List.of(new SimpleGrantedAuthority("ROLE_ADMIN")))
					.build();
			}

			Teacher teacher = teacherRepo.findByEmail(email)
				.orElseThrow(() -> new UsernameNotFoundException("No teacher with that email"));

			return org.springframework.security.core.userdetails.User
				.withUsername(teacher.getEmail())
				.password(teacher.getPassword())
				.authorities(List.of(new SimpleGrantedAuthority("ROLE_TEACHER")))
				// an admin can disable a teacher; Spring Security then refuses the login
				.disabled(teacher.isDisabled())
				.build();
		}

		Student student = studentRepo.findByUsername(normalizedLogin)
			.orElseThrow(() -> new UsernameNotFoundException("No student with that username"));

		return new StudentPrincipal(student);
	}
}
