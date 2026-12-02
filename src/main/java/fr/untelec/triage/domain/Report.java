package fr.untelec.triage.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.Instant;

/** What the staff member wrote, kept exactly as written. */
@Entity
public class Report {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 500)
    private String text;

    /** Null when the language could not be detected (R7). */
    @Enumerated(EnumType.STRING)
    private Language language;

    @Column(nullable = false)
    private Instant createdAt;

    protected Report() {
        // required by JPA
    }

    public Report(String text, Language language) {
        this.text = text;
        this.language = language;
        this.createdAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getText() {
        return text;
    }

    public Language getLanguage() {
        return language;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
