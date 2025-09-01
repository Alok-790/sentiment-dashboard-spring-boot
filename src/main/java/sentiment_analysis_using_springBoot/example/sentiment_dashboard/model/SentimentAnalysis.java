package sentiment_analysis_using_springBoot.example.sentiment_dashboard.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "sentiment_analysis")
public class SentimentAnalysis {

    @Id // Marks this field as the primary key.
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Configures the way the ID is generated (auto-increment).
    private Long id;

    @Column(columnDefinition = "TEXT", nullable = false) // Defines the column type and ensures it cannot be null.
    private String text;

    @Column(nullable = false) // Ensures the column cannot be null.
    private Double polarity;

    @Column(nullable = false) // Ensures the column cannot be null.
    private Double subjectivity;

    @Column(name = "analyzed_at", nullable = false) // Specifies the column name and ensures it cannot be null.
    private LocalDateTime analyzedAt;

    // This method is called automatically by JPA before the entity is saved for the first time.
    @PrePersist
    protected void onCreate() {
        analyzedAt = LocalDateTime.now();
    }

    // --- Getters and Setters ---
    // These are required by JPA to access the fields.

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public Double getPolarity() {
        return polarity;
    }

    public void setPolarity(Double polarity) {
        this.polarity = polarity;
    }

    public Double getSubjectivity() {
        return subjectivity;
    }

    public void setSubjectivity(Double subjectivity) {
        this.subjectivity = subjectivity;
    }

    public LocalDateTime getAnalyzedAt() {
        return analyzedAt;
    }

    public void setAnalyzedAt(LocalDateTime analyzedAt) {
        this.analyzedAt = analyzedAt;
    }
}

