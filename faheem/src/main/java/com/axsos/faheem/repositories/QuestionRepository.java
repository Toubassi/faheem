package com.axsos.faheem.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import com.axsos.faheem.models.Question;

public interface QuestionRepository extends CrudRepository<Question, Long>{
    @Query("""
            select question from Question question where question.topic.subject.id = :subjectId
            and not exists (select test.id from Assessment test join test.questions item where item = question)
            order by question.id
            """)
    List<Question> findLegacyAssessmentQuestions(Long subjectId);

    @Query("""
            select distinct subject.id from Question question join question.topic.subject subject join subject.students student
            where student.id = :studentId
            and not exists (select test.id from Assessment test join test.questions item where item = question)
            """)
    List<Long> findLegacyAssessmentSubjectIds(Long studentId);

    @Query("""
            select question from Question question where question.topic.id = :topicId
            and not exists (select test.id from Assessment test join test.questions item where item = question)
            order by question.id
            """)
    List<Question> findPracticeQuestions(Long topicId);

    // Include legacy bank questions and published tests, while keeping AI drafts private.
    @Query("""
            select question from Question question where question.topic.subject.id = :subjectId
            and (not exists (select test.id from Assessment test join test.questions item where item = question)
                 or exists (select test.id from Assessment test join test.questions item where item = question and test.published = true))
            """)
    List<Question> findPublishedAndLegacyQuestions(Long subjectId);

	// admin: the questions a teacher wrote, so deleting the teacher can let go of them
	List<Question> findByTeacherId(Long teacherId);
}
