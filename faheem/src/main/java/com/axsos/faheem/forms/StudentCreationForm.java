package com.axsos.faheem.forms;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class StudentCreationForm {

	public interface OnCreate {}

	@NotBlank(message = "First name is required.")
	@Size(min = 2, max = 50, message = "First name must be between 2 and 50 characters.")
	private String firstName;

	@NotBlank(message = "Last name is required.")
	@Size(min = 2, max = 50, message = "Last name must be between 2 and 50 characters.")
	private String lastName;

	@NotBlank(message = "Username is required.")
	@Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters.")
	@Pattern(regexp = "^[^@\\s]+$", message = "Student usernames cannot contain @ or spaces.")
	private String username;

	@NotBlank(message = "Password is required.", groups = OnCreate.class)
	@Size(min = 8, max = 100, message = "Password must be between 8 and 100 characters.")
	private String password;

	public String getFirstName() { return firstName; }
	public void setFirstName(String firstName) { this.firstName = firstName == null ? null : firstName.trim(); }

	public String getLastName() { return lastName; }
	public void setLastName(String lastName) { this.lastName = lastName == null ? null : lastName.trim(); }

	public String getUsername() { return username; }
	public void setUsername(String username) { this.username = username == null ? null : username.trim(); }

	public String getPassword() { return password; }
	public void setPassword(String password) { this.password = password; }
}
