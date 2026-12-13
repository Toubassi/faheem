package com.axsos.faheem.repositories;

import java.time.LocalDate;

import org.springframework.data.jpa.repository.JpaRepository;

import com.axsos.faheem.models.DailyTriviaQuestion;

// OUTSIDE THE BASICS: this is the only repository on JpaRepository instead of
// CrudRepository, which is what we use everywhere else.
//
// Why: DailyChallengeService needs saveAndFlush(), and CrudRepository has no
// such method - it only has save(). The difference is WHEN the INSERT reaches
// the database:
//   save()         - Hibernate may hold the INSERT until the transaction commits
//   saveAndFlush() - sends the INSERT to MySQL immediately
//
// That matters because the service wraps the insert in a try/catch for
// DataIntegrityViolationException (two servers inserting the same date). With
// save() the INSERT could fire after the try block has already ended, so the
// catch would never run and the error would escape. saveAndFlush() forces the
// error to happen inside the try, where it is handled.
//
// JpaRepository extends CrudRepository, so every CrudRepository method still
// works here - this only adds saveAndFlush() and a few others on top.
public interface DailyTriviaQuestionRepository extends JpaRepository<DailyTriviaQuestion, LocalDate> {}
