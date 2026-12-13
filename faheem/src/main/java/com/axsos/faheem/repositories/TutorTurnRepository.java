package com.axsos.faheem.repositories;

import java.time.Instant;
import java.util.List;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.transaction.annotation.Transactional;

import com.axsos.faheem.models.TutorTurn;

public interface TutorTurnRepository extends CrudRepository<TutorTurn, Long> {

    // the chat with the tutor about one subject, oldest message first
    List<TutorTurn> findByStudentIdAndSubjectIdAndCreatedAtGreaterThanEqualOrderByCreatedAtAscIdAsc(
            Long studentId, Long subjectId, Instant since);

    // the last 8 turns, sent back to Gemini as the conversation so far
    List<TutorTurn> findTop8ByStudentIdAndSubjectIdAndCreatedAtGreaterThanEqualOrderByCreatedAtDescIdDesc(
            Long studentId, Long subjectId, Instant since);

    // OUTSIDE THE BASICS: @Modifying runs a bulk "delete" query.
    @Modifying
    @Transactional
    @Query("delete from TutorTurn turn where turn.createdAt < :cutoff")
    int purgeExpired(Instant cutoff);
}
