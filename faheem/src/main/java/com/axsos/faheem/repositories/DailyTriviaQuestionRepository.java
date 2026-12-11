package com.axsos.faheem.repositories;

import java.time.LocalDate;

import org.springframework.data.jpa.repository.JpaRepository;

import com.axsos.faheem.models.DailyTriviaQuestion;

public interface DailyTriviaQuestionRepository extends JpaRepository<DailyTriviaQuestion, LocalDate> {}
