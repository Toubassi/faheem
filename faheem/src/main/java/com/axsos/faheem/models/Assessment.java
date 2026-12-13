package com.axsos.faheem.models;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;

@Entity
@Table(name = "assessments")
public class Assessment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false)
    private boolean published;

    @Column(nullable = false)
    private boolean aiGenerated;

    @Lob
    private String curriculumSummary;

    @OneToMany(cascade = CascadeType.PERSIST)
    @JoinTable(name = "assessment_questions", joinColumns = @JoinColumn(name = "assessment_id"),
            inverseJoinColumns = @JoinColumn(name = "question_id"))
    @OrderColumn(name = "question_order")
    private List<Question> questions = new ArrayList<>();

    protected Assessment() {}

    public Assessment(Subject subject, String title, boolean aiGenerated, String curriculumSummary, List<Question> questions) {
        this.subject = subject;
        this.title = title;
        this.aiGenerated = aiGenerated;
        this.curriculumSummary = curriculumSummary;
        this.published = !aiGenerated;
        this.questions.addAll(questions);
    }

    public Long getId() { return id; }
    public Subject getSubject() { return subject; }
    public String getTitle() { return title; }
    public boolean isPublished() { return published; }
    public boolean isAiGenerated() { return aiGenerated; }
    public String getCurriculumSummary() { return curriculumSummary; }
    public List<Question> getQuestions() { return questions; }

    public void publish() { published = true; }
    public void setTitle(String title) { this.title = title; }
    public void setSubject(Subject subject) { this.subject = subject; }
}
