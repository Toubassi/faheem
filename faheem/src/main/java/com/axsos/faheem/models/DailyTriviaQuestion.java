package com.axsos.faheem.models;

import java.time.LocalDate;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "daily_trivia_questions")
public class DailyTriviaQuestion {
    @Id
    private LocalDate challengeDate;
    @Version
    private Long version;
    @Column(nullable = false, length = 2000)
    private String prompt;
    @Column(nullable = false, length = 1000)
    private String choiceA;
    @Column(nullable = false, length = 1000)
    private String choiceB;
    @Column(nullable = false, length = 1000)
    private String choiceC;
    @Column(nullable = false, length = 1000)
    private String choiceD;
    @Column(nullable = false)
    private int correctIndex;

    protected DailyTriviaQuestion() {}

    public DailyTriviaQuestion(LocalDate date, String prompt, List<String> choices, int correctIndex) {
        this.challengeDate = date;
        this.prompt = prompt;
        this.choiceA = choices.get(0);
        this.choiceB = choices.get(1);
        this.choiceC = choices.get(2);
        this.choiceD = choices.get(3);
        this.correctIndex = correctIndex;
    }

    public String prompt() { return prompt; }
    public List<String> choices() { return List.of(choiceA, choiceB, choiceC, choiceD); }
    public int correctIndex() { return correctIndex; }
}
