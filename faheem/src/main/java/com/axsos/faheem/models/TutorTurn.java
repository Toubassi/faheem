package com.axsos.faheem.models;

import java.time.Instant;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotEmpty;

@Entity
@Table(name = "tutor_turns", indexes = {
        @Index(name = "tutor_student_topic_time_idx", columnList = "student_id,topic_id,created_at"),
        @Index(name = "tutor_expiry_idx", columnList = "created_at")
})
public class TutorTurn {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "topic_id", nullable = false)
    private Topic topic;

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

    public TutorTurn(Student student, Topic topic, String prompt, String reply) {
        this.student = student;
        this.topic = topic;
        this.prompt = prompt;
        this.reply = reply;
        this.createdAt = Instant.now();
    }

    public String getPrompt() { return prompt; }
    public String getReply() { return reply; }
}
