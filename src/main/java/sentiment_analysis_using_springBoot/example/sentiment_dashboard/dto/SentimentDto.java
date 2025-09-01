package sentiment_analysis_using_springBoot.example.sentiment_dashboard.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Data Transfer Object for mapping the JSON response from the Python script.
 * The field names here must match the keys in the JSON.
 * Example JSON: {"text": "...", "polarity": 0.5, "subjectivity": 0.8}
 */
@JsonIgnoreProperties(ignoreUnknown = true) // This is a good practice to prevent errors if the JSON has extra fields.
public class SentimentDto {

    private String text;
    private Double polarity;
    private Double subjectivity;

    // Getters and Setters are required for the Jackson JSON library to work.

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
}

