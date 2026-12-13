package com.axsos.faheem.models;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/*
 * A school that subscribes to Faheem.
 *
 * Teachers belong to a school (optional - a teacher can have none).
 * Students do NOT have a school column: a student's school is whatever
 * school their teachers are in.
 *
 * No cascade on either list: deleting a school must never delete its
 * teachers or its payment history. AdminSchoolService refuses to delete
 * a school that still has either.
 */
@Entity
@Table(name="schools")
public class School {

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long id;

	@NotBlank(message="School name is required")
	@Size(min=2, max=100, message="School name must be between 2 and 100 characters")
	@Column(nullable=false, unique=true, length=100)
	private String name;

	// a SubscriptionPlan id: "MONTHLY" or "YEARLY"
	@Column(nullable=false, length=10)
	private String plan;

	// what one payment of the plan costs. BigDecimal, never double, for money.
	@Column(nullable=false, precision=10, scale=2)
	private BigDecimal price;

	// the first day the subscription covers; the first payment is due on this day
	@Column(nullable=false)
	private LocalDate startDate;

	@Column(nullable=false, updatable=false)
	private LocalDateTime createdAt;

	@OneToMany(mappedBy="school")
	private List<Teacher> teachers = new ArrayList<>();

	@OneToMany(mappedBy="school")
	private List<SchoolPayment> payments = new ArrayList<>();

	public School() {}

	@PrePersist
	protected void onCreate() {
		this.createdAt = LocalDateTime.now();
	}

	public SubscriptionPlan getSubscriptionPlan() { return SubscriptionPlan.fromId(plan); }

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }

	public String getName() { return name; }
	public void setName(String name) { this.name = name; }

	public String getPlan() { return plan; }
	public void setPlan(String plan) { this.plan = plan; }

	public BigDecimal getPrice() { return price; }
	public void setPrice(BigDecimal price) { this.price = price; }

	public LocalDate getStartDate() { return startDate; }
	public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

	public LocalDateTime getCreatedAt() { return createdAt; }
	public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

	public List<Teacher> getTeachers() { return teachers; }
	public void setTeachers(List<Teacher> teachers) { this.teachers = teachers; }

	public List<SchoolPayment> getPayments() { return payments; }
	public void setPayments(List<SchoolPayment> payments) { this.payments = payments; }
}
