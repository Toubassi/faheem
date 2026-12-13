package com.axsos.faheem.repositories;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.axsos.faheem.models.SchoolPayment;

@Repository
public interface SchoolPaymentRepository extends CrudRepository<SchoolPayment, Long> {

	// one school's payments, newest period first
	List<SchoolPayment> findBySchoolIdOrderByPeriodStartDesc(Long schoolId);

	long countBySchoolId(Long schoolId);

	/*
	 * Does a payment of this school already cover any day from start to end?
	 * Two periods overlap when each one starts before the other ends.
	 */
	boolean existsBySchoolIdAndPeriodStartLessThanEqualAndPeriodEndGreaterThanEqual(
			Long schoolId, LocalDate end, LocalDate start);

	// all revenue ever recorded (0 when there are no payments yet)
	@Query("select coalesce(sum(payment.amount), 0) from SchoolPayment payment")
	BigDecimal totalRevenue();

	// revenue paid between two dates, both included
	@Query("""
			select coalesce(sum(payment.amount), 0) from SchoolPayment payment
			where payment.paidDate >= :from and payment.paidDate <= :to
			""")
	BigDecimal revenueBetween(LocalDate from, LocalDate to);

	// the ten newest payments, with their school loaded for the list
	@EntityGraph(attributePaths = "school")
	List<SchoolPayment> findTop10ByOrderByPaidDateDescIdDesc();
}
