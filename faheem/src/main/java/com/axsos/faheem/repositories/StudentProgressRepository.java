package com.axsos.faheem.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.axsos.faheem.models.StudentProgress;

@Repository
public interface StudentProgressRepository extends CrudRepository<StudentProgress, Long> {

	// every progress row for one student, across all subjects
	List<StudentProgress> findByStudentId(Long studentId);

	/*
	 * One student's progress on one topic.
	 *
	 * Optional because a student who has never touched a topic has no
	 * row at all. The table has a unique constraint on
	 * (student_id, topic_id), so there can never be two.
	 */
	Optional<StudentProgress> findByStudentIdAndTopicId(Long studentId, Long topicId);
}
