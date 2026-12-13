package com.axsos.faheem.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.axsos.faheem.models.Subject;

@Repository
public interface SubjectRepository extends CrudRepository<Subject, Long> {

	/*
	 * Every subject assigned to one student, A-Z.
	 *
	 * Subject has "List<Student> students", so Spring reads the method
	 * name as: students -> Id, and builds the join through the
	 * student_subjects table for us. No SQL to write.
	 *
	 * We ask the database for this instead of calling
	 * student.getAssignedSubjects(), because that list is LAZY - it is
	 * only filled while the database session is still open. Reading it
	 * in a controller throws LazyInitializationException.
	 */
	@Query("select subject from Subject subject join subject.students student where student.id = :studentId order by lower(coalesce(subject.displayName, subject.name)), subject.id")
	List<Subject> findByStudentsIdOrderByNameAsc(Long studentId);

	// every subject one teacher owns
	@Query("select subject from Subject subject where subject.teacher.id = :teacherId order by lower(coalesce(subject.displayName, subject.name)), subject.id")
	List<Subject> findByTeacherIdOrderByNameAsc(Long teacherId);

	@Query("""
			select subject from Subject subject
			where subject.teacher.id <> :teacherId
			  and not exists (select 1 from Subject own where own.teacher.id = :teacherId
			      and lower(coalesce(own.displayName, own.name)) = lower(coalesce(subject.displayName, subject.name)))
			order by lower(coalesce(subject.displayName, subject.name)), subject.id
			""")
	List<Subject> findAvailableForTeacher(Long teacherId);

	Optional<Subject> findByIdAndTeacherId(Long id, Long teacherId);
	Optional<Subject> findDistinctByIdAndStudentsId(Long id, Long studentId);

	// admin: subjects one teacher owns (deleting a teacher is blocked while this is above 0)
	long countByTeacherId(Long teacherId);
}
