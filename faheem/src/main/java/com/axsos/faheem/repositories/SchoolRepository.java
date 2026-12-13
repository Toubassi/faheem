package com.axsos.faheem.repositories;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.axsos.faheem.models.School;

@Repository
public interface SchoolRepository extends CrudRepository<School, Long> {

	// every school A-Z, for dropdowns
	List<School> findAllByOrderByNameAsc();

	boolean existsByNameIgnoreCase(String name);
	boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

	/*
	 * One row per school with its counts and payment totals, for the
	 * Schools and Revenue pages. Each number is a sub-query, so the
	 * database counts instead of us loading every teacher and payment.
	 *
	 * studentCount uses count(distinct ...): a student taught by two
	 * teachers of the same school is still one student of that school.
	 */
	@Query("""
			select school.id as id, school.name as name, school.plan as plan, school.price as price,
			       school.startDate as startDate,
			       (select count(teacher) from Teacher teacher where teacher.school = school) as teacherCount,
			       (select count(distinct student) from Student student join student.teachers link
			        where link.school = school) as studentCount,
			       (select coalesce(sum(payment.amount), 0) from SchoolPayment payment
			        where payment.school = school) as totalPaid,
			       (select count(payment) from SchoolPayment payment where payment.school = school) as paymentCount,
			       (select max(payment.periodEnd) from SchoolPayment payment where payment.school = school) as paidThrough
			from School school
			order by lower(school.name), school.id
			""")
	List<SchoolRow> findAdminRows();

	interface SchoolRow {
		Long getId();
		String getName();
		String getPlan();
		BigDecimal getPrice();
		LocalDate getStartDate();
		long getTeacherCount();
		long getStudentCount();
		BigDecimal getTotalPaid();
		long getPaymentCount();
		LocalDate getPaidThrough();
	}
}
