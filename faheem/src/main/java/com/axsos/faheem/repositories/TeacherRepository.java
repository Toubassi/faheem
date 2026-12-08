package com.axsos.faheem.repositories;

import java.util.Optional;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.axsos.faheem.models.Teacher;

@Repository
public interface TeacherRepository extends CrudRepository<Teacher, Long> {

	Optional<Teacher> findByEmail(String email);

	boolean existsByEmail(String email);
}
