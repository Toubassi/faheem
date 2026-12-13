package com.axsos.faheem.forms;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// The "Add an admin" form on /admin/admins.
public class AdminForm {

	@NotBlank(message = "Email is required.")
	@Email(message = "Enter a valid email address.")
	@Size(max = 120, message = "Email must be at most 120 characters.")
	private String email;

	@NotBlank(message = "Password is required.")
	@Size(min = 8, max = 100, message = "Password must be between 8 and 100 characters.")
	private String password;

	@NotBlank(message = "Please confirm the password.")
	private String confirmPassword;

	public String getEmail() { return email; }
	public void setEmail(String email) { this.email = email == null ? null : email.trim(); }

	public String getPassword() { return password; }
	public void setPassword(String password) { this.password = password; }

	public String getConfirmPassword() { return confirmPassword; }
	public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
}
