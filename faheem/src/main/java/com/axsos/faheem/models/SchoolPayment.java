package com.axsos.faheem.models;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

/*
 * One payment from a school: how much, when it was paid, and which days
 * of the subscription it covers (periodStart to periodEnd, both included).
 * Each payment is its own row, so revenue is just the sum of the rows.
 */
@Entity
@Table(name="school_payments")
public class SchoolPayment {

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch=FetchType.LAZY, optional=false)
	@JoinColumn(name="school_id", nullable=false)
	private School school;

	@Column(nullable=false, precision=10, scale=2)
	private BigDecimal amount;

	@Column(nullable=false)
	private LocalDate paidDate;

	@Column(nullable=false)
	private LocalDate periodStart;

	@Column(nullable=false)
	private LocalDate periodEnd;

	@Column(nullable=false, updatable=false)
	private LocalDateTime createdAt;

	public SchoolPayment() {}

	@PrePersist
	protected void onCreate() {
		this.createdAt = LocalDateTime.now();
	}

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }

	public School getSchool() { return school; }
	public void setSchool(School school) { this.school = school; }

	public BigDecimal getAmount() { return amount; }
	public void setAmount(BigDecimal amount) { this.amount = amount; }

	public LocalDate getPaidDate() { return paidDate; }
	public void setPaidDate(LocalDate paidDate) { this.paidDate = paidDate; }

	public LocalDate getPeriodStart() { return periodStart; }
	public void setPeriodStart(LocalDate periodStart) { this.periodStart = periodStart; }

	public LocalDate getPeriodEnd() { return periodEnd; }
	public void setPeriodEnd(LocalDate periodEnd) { this.periodEnd = periodEnd; }

	public LocalDateTime getCreatedAt() { return createdAt; }
}
