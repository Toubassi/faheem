package com.axsos.faheem.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.axsos.faheem.models.SubscriptionPlan;

/*
 * One school's subscription, worked out by AdminSchoolService.accounts():
 * its counts, how much it has paid, and whether a payment is due.
 *
 * The rule:
 *   next due date = the day after the last covered day
 *                   (or the start date when nothing is paid yet)
 *   OVERDUE  - the next due date has passed
 *   DUE      - it is today or within the next 7 days
 *   UPCOMING - nothing paid yet and the start date is more than 7 days away
 *   PAID     - paid up past the next 7 days
 *
 * A plain class with getters so JSPs can read ${account.status}.
 */
public class SchoolAccount {

	public static final int DUE_SOON_DAYS = 7;

	private final Long id;
	private final String name;
	private final SubscriptionPlan plan;
	private final BigDecimal price;
	private final LocalDate startDate;
	private final long teacherCount;
	private final long studentCount;
	private final BigDecimal totalPaid;
	private final long paymentCount;
	private final LocalDate paidThrough;
	private final LocalDate nextDue;
	private final String status;
	private final long daysOverdue;

	public SchoolAccount(Long id, String name, SubscriptionPlan plan, BigDecimal price, LocalDate startDate,
			long teacherCount, long studentCount, BigDecimal totalPaid, long paymentCount,
			LocalDate paidThrough, LocalDate today) {
		this.id = id;
		this.name = name;
		this.plan = plan;
		this.price = price;
		this.startDate = startDate;
		this.teacherCount = teacherCount;
		this.studentCount = studentCount;
		this.totalPaid = totalPaid;
		this.paymentCount = paymentCount;
		this.paidThrough = paidThrough;
		this.nextDue = paidThrough == null ? startDate : paidThrough.plusDays(1);

		if (nextDue.isBefore(today)) {
			status = "OVERDUE";
		} else if (!nextDue.isAfter(today.plusDays(DUE_SOON_DAYS))) {
			status = "DUE";
		} else if (paidThrough == null) {
			status = "UPCOMING";
		} else {
			status = "PAID";
		}
		this.daysOverdue = "OVERDUE".equals(status) ? today.toEpochDay() - nextDue.toEpochDay() : 0;
	}

	public String getStatusLabel() {
		switch (status) {
			case "OVERDUE": return "Overdue";
			case "DUE": return "Due soon";
			case "UPCOMING": return "Not started";
			default: return "Paid up";
		}
	}

	public boolean isOverdue() { return "OVERDUE".equals(status); }
	public boolean isDue() { return "DUE".equals(status); }

	public Long getId() { return id; }
	public String getName() { return name; }
	public SubscriptionPlan getPlan() { return plan; }
	public BigDecimal getPrice() { return price; }
	public LocalDate getStartDate() { return startDate; }
	public long getTeacherCount() { return teacherCount; }
	public long getStudentCount() { return studentCount; }
	public BigDecimal getTotalPaid() { return totalPaid; }
	public long getPaymentCount() { return paymentCount; }
	public LocalDate getPaidThrough() { return paidThrough; }
	public LocalDate getNextDue() { return nextDue; }
	public String getStatus() { return status; }
	public long getDaysOverdue() { return daysOverdue; }
}
