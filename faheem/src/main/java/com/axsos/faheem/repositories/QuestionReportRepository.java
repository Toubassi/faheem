package com.axsos.faheem.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import com.axsos.faheem.models.QuestionReport;

public interface QuestionReportRepository extends CrudRepository<QuestionReport, Long> {

	// Open reports on this teacher's own subjects, oldest first.
	@Query("""
			select report from QuestionReport report join fetch report.student
			join fetch report.subject subject
			where subject.teacher.id = :teacherId and report.resolved = false
			order by report.createdAt
			""")
	List<QuestionReport> findOpenForTeacher(Long teacherId);

	// admin: a student's question reports, removed before the student is deleted
	List<QuestionReport> findByStudentId(Long studentId);
}
