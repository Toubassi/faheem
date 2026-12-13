package com.axsos.faheem.repositories;

import java.time.LocalDate;

import org.springframework.data.repository.CrudRepository;

import com.axsos.faheem.models.DailyTriviaQuestion;

// One trivia question per day. CrudRepository like every other repository;
// DailyChallengeService saves in its own small transaction so a clash
// between two servers is caught right where it happens.
public interface DailyTriviaQuestionRepository extends CrudRepository<DailyTriviaQuestion, LocalDate> {}
