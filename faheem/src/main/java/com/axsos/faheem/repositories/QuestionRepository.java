package com.axsos.faheem.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import com.axsos.faheem.models.Question;

public interface QuestionRepository extends CrudRepository<Question, Long> {

    // Practice questions of a subject: the question bank, i.e. every question
    // of the subject that is not part of an assessment (assessment questions
    // stay private to the assessment).
    @Query("""
            select question from Question question where question.subject.id = :subjectId
            and not exists (select test.id from Assessment test join test.questions item where item = question)
            order by question.id
            """)
    List<Question> findPracticeQuestions(Long subjectId);

	// admin: the questions a teacher wrote, so deleting the teacher can let go of them
	List<Question> findByTeacherId(Long teacherId);
}
