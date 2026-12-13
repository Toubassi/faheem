package com.axsos.faheem.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import com.axsos.faheem.models.Assessment;

public interface AssessmentRepository extends CrudRepository<Assessment, Long> {

    boolean existsBySubjectId(Long subjectId);

    // the teacher's assessments page, newest first
    List<Assessment> findBySubjectTeacherIdOrderByIdDesc(Long teacherId);

    // drafts waiting on the teacher dashboard
    List<Assessment> findBySubjectTeacherIdAndPublishedFalseOrderByIdDesc(Long teacherId);

    // OUTSIDE THE BASICS: @EntityGraph loads the questions in the same query,
    // so a JSP can read them after the database session is closed.
    @EntityGraph(attributePaths = {"questions", "subject"})
    Optional<Assessment> findByIdAndSubjectTeacherId(Long id, Long teacherId);

    // Published assessments of the subjects assigned to this student.
    @Query("""
            select distinct test from Assessment test join test.subject subject join subject.students student
            where student.id = :studentId and test.published = true
            order by test.id desc
            """)
    List<Assessment> findPublishedForStudent(Long studentId);

    // One published assessment, only if its subject is assigned to the student.
    @EntityGraph(attributePaths = {"questions", "subject"})
    @Query("""
            select test from Assessment test
            where test.id = :id and test.published = true
              and exists (select 1 from test.subject.students student where student.id = :studentId)
            """)
    Optional<Assessment> findOnePublishedForStudent(Long id, Long studentId);
}
