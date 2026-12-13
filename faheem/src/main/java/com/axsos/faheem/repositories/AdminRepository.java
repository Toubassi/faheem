package com.axsos.faheem.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.axsos.faheem.models.Admin;

@Repository
public interface AdminRepository extends CrudRepository<Admin, Long> {

	Optional<Admin> findByEmail(String email);

	boolean existsByEmail(String email);

	// the Admins page, A-Z
	List<Admin> findAllByOrderByEmailAsc();
}
