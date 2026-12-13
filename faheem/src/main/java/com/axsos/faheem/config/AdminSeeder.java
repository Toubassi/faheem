package com.axsos.faheem.config;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.axsos.faheem.services.AdminService;

/*
 * Creates the three starting admins when the app starts:
 *     emil@faheem.com, bashar@faheem.com, yousef@faheem.com
 *
 * They share ONE starting password, read from an ENVIRONMENT VARIABLE set
 * in the run configuration (STS: Run > Run Configurations > Environment):
 *
 *     FAHEEM_ADMIN_PASSWORD
 *
 * It is NOT in application.properties and NOT in the code, so it never
 * ends up in git. If it is missing, no admin is made. An admin that
 * already exists is left alone (its password is not overwritten), so
 * each admin can keep the password they use now. After this, admins add
 * more admins from /admin/admins.
 *
 * OUTSIDE THE BOOTCAMP BASICS:
 * - CommandLineRunner: Spring calls run() once, right after startup
 *   (same idea as DataSeeder).
 * - @Value("${NAME:}"): reads a setting from Spring's Environment, which
 *   includes the operating system's environment variables. The ":" with
 *   nothing after it means "empty if not set" instead of crashing.
 */
@Component
public class AdminSeeder implements CommandLineRunner {

	// email addresses are not secrets, so they can live in the code
	private static final List<String> STARTING_ADMINS =
			List.of("emil@faheem.com", "bashar@faheem.com", "yousef@faheem.com");

	private final AdminService adminService;
	private final String password;

	public AdminSeeder(AdminService adminService, @Value("${FAHEEM_ADMIN_PASSWORD:}") String password) {
		this.adminService = adminService;
		this.password = password;
	}

	@Override
	public void run(String... args) {
		// A failure here must not stop the whole site from starting, so it is
		// caught and printed. seedAdmins is @Transactional: nothing is half-saved.
		try {
			for (String line : adminService.seedAdmins(STARTING_ADMINS, password)) {
				System.out.println("[AdminSeeder] " + line);
			}
		} catch (RuntimeException e) {
			System.out.println("[AdminSeeder] could not create the starting admins, the app runs without them: "
					+ e.getMessage());
		}
	}
}
