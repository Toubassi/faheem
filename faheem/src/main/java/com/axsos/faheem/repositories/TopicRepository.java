package com.axsos.faheem.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.axsos.faheem.models.Topic;

@Repository
public interface TopicRepository extends CrudRepository<Topic, Long> {

	/*
	 * The topics inside one subject, in the order they were created.
	 *
	 * Same reason as SubjectRepository: subject.getTopics() is a LAZY
	 * @OneToMany, so we query for it rather than reading it off the
	 * entity after the session has closed.
	 */
	List<Topic> findBySubjectIdOrderByIdAsc(Long subjectId);

	// how many topics a subject has, without loading them all
	long countBySubjectId(Long subjectId);

	boolean existsBySubjectIdAndNameIgnoreCase(Long subjectId, String name);
	boolean existsBySubjectIdAndNameIgnoreCaseAndIdNot(Long subjectId, String name, Long id);
	Optional<Topic> findByIdAndSubjectId(Long id, Long subjectId);
}
