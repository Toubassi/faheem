package com.axsos.faheem.models;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "practice_activities", indexes = @Index(columnList = "student_id,completed_at"))
public class PracticeActivity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // The student owns this activity, so it follows the existing student-deletion cascade.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(name = "completed_at", nullable = false)
    private LocalDateTime completedAt;

    protected PracticeActivity() {}

    public PracticeActivity(Student student, LocalDateTime completedAt) {
        this.student = student;
        this.completedAt = completedAt;
    }
}
