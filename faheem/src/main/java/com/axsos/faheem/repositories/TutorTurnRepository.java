package com.axsos.faheem.repositories;

import java.time.Instant;
import java.util.List;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.transaction.annotation.Transactional;
import com.axsos.faheem.models.TutorTurn;

public interface TutorTurnRepository extends CrudRepository<TutorTurn, Long> {
    List<TutorTurn> findByStudentIdAndTopicIdAndCreatedAtGreaterThanEqualOrderByCreatedAtAscIdAsc(
            Long studentId, Long topicId, Instant since);
    List<TutorTurn> findTop8ByStudentIdAndTopicIdAndCreatedAtGreaterThanEqualOrderByCreatedAtDescIdDesc(
            Long studentId, Long topicId, Instant since);

    @Modifying
    @Transactional
    @Query("delete from TutorTurn turn where turn.createdAt < :cutoff")
    int purgeExpired(Instant cutoff);
}
