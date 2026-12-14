package com.axsos.faheem.models;

import java.time.Instant;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotEmpty;

@Entity
@Table(name = "tutor_turns", indexes = {
        @Index(name = "tutor_student_subject_time_idx", columnList = "student_id,subject_id,created_at"),
        @Index(name = "tutor_expiry_idx", columnList = "created_at")
}) //we are using @index to improve queries since we are deleting the chats every 3 days automatically
public class TutorTurn {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    // nullable in the database only so the column can be added to old rows (see SubjectMigration)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subject_id")
    private Subject subject;

    @Lob
    @Column(nullable = false)
    private String prompt;

    // Store complete model replies, including long worked examples.
    @NotEmpty
    @Lob
    @Column(nullable = false, columnDefinition = "LONGTEXT")
    private String reply;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected TutorTurn() {}

    public TutorTurn(Student student, Subject subject, String prompt, String reply) {
        this.student = student;
        this.subject = subject;
        this.prompt = prompt;
        this.reply = reply;
        this.createdAt = Instant.now();
    }

    public String getPrompt() { return prompt; }
    public String getReply() { return reply; }
}
