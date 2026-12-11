package com.axsos.faheem.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import com.axsos.faheem.models.Assessment;
import jakarta.persistence.LockModeType;

public interface AssessmentRepository extends CrudRepository<Assessment, Long> {
    boolean existsBySubjectId(Long subjectId);
    List<Assessment> findBySubjectIdOrderByIdDesc(Long subjectId);
    @EntityGraph(attributePaths = "subject")
    List<Assessment> findBySubjectTeacherIdAndPublishedFalseOrderByIdDesc(Long teacherId);
    List<Assessment> findDistinctBySubjectStudentsIdAndPublishedTrueOrderByIdDesc(Long studentId);
    @EntityGraph(attributePaths = {"questions", "subject"})
    Optional<Assessment> findByIdAndSubjectTeacherId(Long id, Long teacherId);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select assessment from Assessment assessment where assessment.id = :id and assessment.subject.teacher.id = :teacherId")
    Optional<Assessment> findOwnedDraftForUpdate(Long id, Long teacherId);
    @EntityGraph(attributePaths = {"questions.topic", "subject"})
    Optional<Assessment> findDistinctByIdAndSubjectStudentsIdAndPublishedTrue(Long id, Long studentId);
}
