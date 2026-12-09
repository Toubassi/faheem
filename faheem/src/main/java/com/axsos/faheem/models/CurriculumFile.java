package com.axsos.faheem.models;

import jakarta.persistence.*;

@Entity
@Table(name = "curriculum_files")
public class CurriculumFile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;

    @Column(nullable = false, length = 16)
    private String mediaType;

    @Lob
    @Column(nullable = false, columnDefinition = "LONGBLOB")
    private byte[] content;

    protected CurriculumFile() {}

    public CurriculumFile(Subject subject, String mediaType, byte[] content) {
        this.subject = subject;
        this.mediaType = mediaType;
        this.content = content;
    }

    public String getMediaType() { return mediaType; }
    public byte[] getContent() { return content; }
}
