package com.axsos.faheem.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import com.axsos.faheem.models.ShopPurchase;

public interface ShopPurchaseRepository extends CrudRepository<ShopPurchase, Long> {

	List<ShopPurchase> findByStudentIdOrderByBoughtAtDesc(Long studentId);

	// Classroom items this teacher's students bought and the teacher has not handed out yet.
	@Query("""
			select purchase from ShopPurchase purchase join fetch purchase.student student
			join student.teachers teacher
			where teacher.id = :teacherId and purchase.done = false
			order by purchase.boughtAt
			""")
	List<ShopPurchase> findOpenForTeacher(Long teacherId);

	// admin: a student's purchases, removed before the student is deleted
	List<ShopPurchase> findByStudentId(Long studentId);
}
