package com.axsos.faheem.repositories;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import com.axsos.faheem.models.CurriculumFile;

public interface CurriculumFileRepository extends CrudRepository<CurriculumFile, Long> {
    List<CurriculumFile> findBySubjectIdOrderByIdAsc(Long subjectId);
    long countBySubjectId(Long subjectId);
}
