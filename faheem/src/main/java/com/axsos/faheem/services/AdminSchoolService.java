package com.axsos.faheem.services;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.axsos.faheem.dto.SchoolAccount;
import com.axsos.faheem.models.School;
import com.axsos.faheem.models.SchoolPayment;
import com.axsos.faheem.models.SubscriptionPlan;
import com.axsos.faheem.models.Teacher;
import com.axsos.faheem.repositories.SchoolPaymentRepository;
import com.axsos.faheem.repositories.SchoolRepository;
import com.axsos.faheem.repositories.SchoolRepository.SchoolRow;
import com.axsos.faheem.repositories.TeacherRepository;

/**
 * Admin: schools, their subscriptions, payments and revenue.
 *
 * Every date check uses the app's Clock (ClassroomTimeConfig), so "today"
 * is the school's day, not the server's.
 */
@Service
public class AdminSchoolService {

	// the largest amount a DECIMAL(10,2) column can hold
	private static final BigDecimal MAX_AMOUNT = new BigDecimal("99999999.99");

	private final SchoolRepository schoolRepo;
	private final SchoolPaymentRepository schoolPaymentRepo;
	private final TeacherRepository teacherRepo;
	private final Clock clock;

	public AdminSchoolService(SchoolRepository schoolRepo, SchoolPaymentRepository schoolPaymentRepo,
			TeacherRepository teacherRepo, Clock clock) {
		this.schoolRepo = schoolRepo;
		this.schoolPaymentRepo = schoolPaymentRepo;
		this.teacherRepo = teacherRepo;
		this.clock = clock;
	}

	public LocalDate today() {
		return LocalDate.now(clock);
	}

	// ---- schools ----

	// every school with its counts, totals and due status, A-Z
	public List<SchoolAccount> accounts() {
		LocalDate today = today();
		List<SchoolAccount> accounts = new ArrayList<>();
		for (SchoolRow row : schoolRepo.findAdminRows()) {
			accounts.add(new SchoolAccount(row.getId(), row.getName(), SubscriptionPlan.fromId(row.getPlan()),
					row.getPrice(), row.getStartDate(), row.getTeacherCount(), row.getStudentCount(),
					row.getTotalPaid(), row.getPaymentCount(), row.getPaidThrough(), today));
		}
		return accounts;
	}

	public SchoolAccount account(Long schoolId) {
		for (SchoolAccount account : accounts()) {
			if (account.getId().equals(schoolId)) return account;
		}
		throw new ResponseStatusException(HttpStatus.NOT_FOUND, "School not found.");
	}

	public List<School> allSchools() {
		return schoolRepo.findAllByOrderByNameAsc();
	}

	public School find(Long id) {
		return schoolRepo.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "School not found."));
	}

	@Transactional
	public School create(String name, String plan, String price, String startDate) {
		School school = new School();
		fill(school, null, name, plan, price, startDate);
		return schoolRepo.save(school);
	}

	@Transactional
	public void edit(Long id, String name, String plan, String price, String startDate) {
		fill(find(id), id, name, plan, price, startDate);
	}

	/*
	 * A school is only deleted when nothing points at it:
	 * - teachers: unassign or move them first (they are never deleted with it)
	 * - payments: deleting them would take money out of the revenue totals,
	 *   so a school that has ever paid is kept for the records.
	 */
	@Transactional
	public void delete(Long id) {
		School school = find(id);
		long teacherCount = teacherRepo.countBySchoolId(id);
		if (teacherCount > 0) {
			throw new IllegalArgumentException("This school still has " + teacherCount
					+ (teacherCount == 1 ? " teacher" : " teachers") + ". Move or unassign them first.");
		}
		long paymentCount = schoolPaymentRepo.countBySchoolId(id);
		if (paymentCount > 0) {
			throw new IllegalArgumentException("This school has " + paymentCount
					+ (paymentCount == 1 ? " payment" : " payments")
					+ " recorded. It is kept so the revenue history stays complete.");
		}
		schoolRepo.delete(school);
	}

	// teachers of this school, and everyone else (for the "add a teacher" dropdown)
	public List<Teacher> teachersOf(Long schoolId) {
		return teacherRepo.findBySchoolIdOrderByFirstNameAscLastNameAsc(schoolId);
	}

	@Transactional(readOnly = true)
	public List<Teacher> teachersNotIn(Long schoolId) {
		List<Teacher> others = new ArrayList<>();
		for (Teacher teacher : teacherRepo.findAllByOrderByFirstNameAscLastNameAsc()) {
			if (teacher.getSchool() == null || !teacher.getSchool().getId().equals(schoolId)) {
				others.add(teacher);
			}
		}
		return others;
	}

	private void fill(School school, Long id, String name, String plan, String price, String startDate) {
		String cleaned = CurriculumService.required(name, 100, "School name");
		if (cleaned.length() < 2) throw new IllegalArgumentException("School name must be at least 2 characters.");
		boolean taken = id == null ? schoolRepo.existsByNameIgnoreCase(cleaned)
				: schoolRepo.existsByNameIgnoreCaseAndIdNot(cleaned, id);
		if (taken) throw new IllegalArgumentException("A school with this name already exists.");
		SubscriptionPlan chosen = SubscriptionPlan.fromId(plan);
		if (chosen == null) throw new IllegalArgumentException("Choose a monthly or yearly plan.");

		school.setName(cleaned);
		school.setPlan(chosen.getId());
		school.setPrice(money(price, "Price"));
		school.setStartDate(date(startDate, "Start date"));
	}

	// ---- payments ----

	public List<SchoolPayment> paymentsOf(Long schoolId) {
		return schoolPaymentRepo.findBySchoolIdOrderByPeriodStartDesc(schoolId);
	}

	/*
	 * What the next payment would normally be, to fill in the form:
	 * the plan's price, paid today, covering one plan period from the
	 * next due date. Not saved.
	 */
	public SchoolPayment suggestedPayment(Long schoolId) {
		School school = find(schoolId);
		SchoolAccount account = account(schoolId);
		SchoolPayment payment = new SchoolPayment();
		payment.setAmount(school.getPrice());
		payment.setPaidDate(today());
		payment.setPeriodStart(account.getNextDue());
		payment.setPeriodEnd(account.getNextDue().plusMonths(school.getSubscriptionPlan().getMonths()).minusDays(1));
		return payment;
	}

	@Transactional
	public SchoolPayment recordPayment(Long schoolId, String amount, String paidDate,
			String periodStart, String periodEnd) {
		School school = find(schoolId);
		SchoolPayment payment = new SchoolPayment();
		payment.setSchool(school);
		payment.setAmount(money(amount, "Amount"));
		payment.setPaidDate(date(paidDate, "Paid date"));
		payment.setPeriodStart(date(periodStart, "Period start"));
		payment.setPeriodEnd(date(periodEnd, "Period end"));

		if (payment.getPaidDate().isAfter(today())) {
			throw new IllegalArgumentException("The paid date cannot be in the future.");
		}
		if (payment.getPeriodEnd().isBefore(payment.getPeriodStart())) {
			throw new IllegalArgumentException("The period must end on or after the day it starts.");
		}
		// two payments for the same days would make "paid through" and revenue misleading
		if (schoolPaymentRepo.existsBySchoolIdAndPeriodStartLessThanEqualAndPeriodEndGreaterThanEqual(
				schoolId, payment.getPeriodEnd(), payment.getPeriodStart())) {
			throw new IllegalArgumentException("Another payment already covers some of these days.");
		}
		return schoolPaymentRepo.save(payment);
	}

	// ---- revenue ----

	public BigDecimal totalRevenue() {
		return schoolPaymentRepo.totalRevenue();
	}

	public BigDecimal revenueThisMonth() {
		LocalDate today = today();
		return schoolPaymentRepo.revenueBetween(today.withDayOfMonth(1), today);
	}

	public BigDecimal revenueThisYear() {
		LocalDate today = today();
		return schoolPaymentRepo.revenueBetween(today.withDayOfYear(1), today);
	}

	public List<SchoolPayment> recentPayments() {
		return schoolPaymentRepo.findTop10ByOrderByPaidDateDescIdDesc();
	}

	// schools that are overdue (longest overdue first), then due soon (soonest first)
	public List<SchoolAccount> needingPayment(List<SchoolAccount> accounts) {
		List<SchoolAccount> result = new ArrayList<>();
		for (SchoolAccount account : accounts) {
			if (account.isOverdue() || account.isDue()) result.add(account);
		}
		result.sort(Comparator.comparing(SchoolAccount::getNextDue));
		return result;
	}

	// highest total first, for the "revenue per school" table
	public List<SchoolAccount> byRevenue(List<SchoolAccount> accounts) {
		List<SchoolAccount> sorted = new ArrayList<>(accounts);
		sorted.sort(Comparator.comparing(SchoolAccount::getTotalPaid).reversed()
				.thenComparing(SchoolAccount::getName, String.CASE_INSENSITIVE_ORDER));
		return sorted;
	}

	// ---- parsing the form text ----

	private BigDecimal money(String value, String label) {
		BigDecimal amount;
		try {
			amount = new BigDecimal(value == null ? "" : value.trim());
		} catch (NumberFormatException exception) {
			throw new IllegalArgumentException(label + " must be a number, like 120 or 99.50.");
		}
		if (amount.signum() <= 0) throw new IllegalArgumentException(label + " must be more than 0.");
		if (amount.scale() > 2) throw new IllegalArgumentException(label + " can have at most 2 decimals.");
		if (amount.compareTo(MAX_AMOUNT) > 0) throw new IllegalArgumentException(label + " is too large.");
		return amount;
	}

	private LocalDate date(String value, String label) {
		try {
			return LocalDate.parse(value == null ? "" : value.trim());
		} catch (DateTimeParseException exception) {
			throw new IllegalArgumentException(label + " is required (YYYY-MM-DD).");
		}
	}
}
