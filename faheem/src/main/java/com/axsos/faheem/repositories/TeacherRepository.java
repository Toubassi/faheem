package com.axsos.faheem.repositories;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.axsos.faheem.models.Teacher;

@Repository
public interface TeacherRepository extends CrudRepository<Teacher, Long> {

	Optional<Teacher> findByEmail(String email);

	@EntityGraph(attributePaths = "subjects")
	Optional<Teacher> findWithSubjectsByEmail(String email);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select teacher from Teacher teacher where teacher.id = :id")
	Optional<Teacher> findLockedById(Long id);

	boolean existsByEmail(String email);

	// every teacher, A-Z - for the "add a teacher" picker
	List<Teacher> findAllByOrderByFirstNameAscLastNameAsc();

	/*
	 * The teachers of one student.
	 *
	 * Teacher.students is the mappedBy side of the many-to-many, so Spring
	 * reads "students -> Id" and joins through student_teachers.
	 *
	 * Distinct, because a join across a many-to-many can return the same
	 * teacher more than once.
	 *
	 * This is its own query rather than an @EntityGraph on Student, because
	 * fetching teachers AND assignedSubjects in one go would be two Lists
	 * in a single query - MultipleBagFetchException. The caller sorts.
	 */
	List<Teacher> findDistinctByStudentsId(Long studentId);
}
