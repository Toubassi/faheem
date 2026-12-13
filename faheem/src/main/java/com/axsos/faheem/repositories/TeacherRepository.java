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

	// admin overview: the five newest teacher accounts
	List<Teacher> findTop5ByOrderByCreatedAtDesc();

	/*
	 * admin Teachers page: one row per teacher with their school (if any) and
	 * how many subjects and students they have. "left join" keeps teachers
	 * who have no school; a plain join would drop them. The counts are sub-queries, so the database does
	 * the counting instead of loading every subject and student.
	 */
	@Query("""
			select teacher.id as id, teacher.firstName as firstName, teacher.lastName as lastName,
			       teacher.email as email, teacher.disabled as disabled, teacher.createdAt as createdAt,
			       school.id as schoolId, school.name as schoolName,
			       (select count(subject) from Subject subject where subject.teacher = teacher) as subjectCount,
			       (select count(student) from Student student join student.teachers link where link = teacher) as studentCount
			from Teacher teacher left join teacher.school school
			order by lower(teacher.firstName), lower(teacher.lastName), teacher.id
			""")
	List<AdminTeacherRow> findAdminRows();

	// the teachers of one school, A-Z
	List<Teacher> findBySchoolIdOrderByFirstNameAscLastNameAsc(Long schoolId);

	long countBySchoolId(Long schoolId);

	interface AdminTeacherRow {
		Long getId();
		String getFirstName();
		String getLastName();
		String getEmail();
		boolean isDisabled();
		java.time.LocalDateTime getCreatedAt();
		Long getSchoolId();        // null when the teacher has no school
		String getSchoolName();
		long getSubjectCount();
		long getStudentCount();
	}
}
