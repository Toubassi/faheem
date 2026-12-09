package com.axsos.faheem.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.axsos.faheem.models.Teacher;

@Repository
public interface TeacherRepository extends CrudRepository<Teacher, Long> {

	Optional<Teacher> findByEmail(String email);

	@EntityGraph(attributePaths = "subjects")
	Optional<Teacher> findWithSubjectsByEmail(String email);

	boolean existsByEmail(String email);

	// every teacher, A-Z - for the "add a teacher" picker
	List<Teacher> findAllByOrderByFirstNameAscLastNameAsc();
}
