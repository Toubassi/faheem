package com.axsos.faheem.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.axsos.faheem.models.StudentAnswer;
import com.axsos.faheem.repositories.StudentAnswerRepository;

@Service
public class StudentAnswerService {
	public final StudentAnswerRepository studentAnswerRepo;
	
	public StudentAnswerService(StudentAnswerRepository studentAnswerRepo) {
		this.studentAnswerRepo = studentAnswerRepo;
	}
	
	// Retrieve all answers for one assessment
    public List<StudentAnswer> findAttemptAnswers(
            Long attemptId) {

        return studentAnswerRepo
                .findByQuizAttemptId(attemptId);
    }
}
