package com.axsos.faheem.models;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/*
 * A school admin. Its own table, not a flag on Teacher, so an admin is
 * never mixed into teacher lists and a teacher can never become one by
 * editing a column.
 *
 * Admins sign in on the normal /login page with their email, like
 * teachers, and get ROLE_ADMIN. The three starting admins are created at
 * startup (see AdminSeeder); after that any admin can add more.
 */
@Entity
@Table(name="admins")
public class Admin {

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long id;

	// the admin signs in with this
	@NotBlank(message="Email is required")
	@Email(message="Enter a valid email address")
	@Size(max=120, message="Email must be at most 120 characters")
	@Column(nullable=false, unique=true, length=120)
	private String email;

	// BCrypt hash only
	@NotBlank(message="Password is required")
	@Column(nullable=false, length=100)
	private String password;

	@Column(nullable=false, updatable=false)
	private LocalDateTime createdAt;

	public Admin() {}

	@PrePersist
	protected void onCreate() {
		this.createdAt = LocalDateTime.now();
	}

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }

	public String getEmail() { return email; }
	public void setEmail(String email) { this.email = email; }

	public String getPassword() { return password; }
	public void setPassword(String password) { this.password = password; }

	public LocalDateTime getCreatedAt() { return createdAt; }
	public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
