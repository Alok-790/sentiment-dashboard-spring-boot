package sentiment_analysis_using_springBoot.example.sentiment_dashboard.repository;

import sentiment_analysis_using_springBoot.example.sentiment_dashboard.model.SentimentAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * This interface is a Spring Data JPA repository for SentimentAnalysis entities.
 * JpaRepository provides all the standard database operations (CRUD - Create, Read, Update, Delete).
 * We don't need to write any implementation code. Spring will do it for us.
 */
@Repository
public interface SentimentAnalysisRepository extends JpaRepository<SentimentAnalysis, Long> {
    // JpaRepository<SentimentAnalysis, Long> means this repository works with the
    // SentimentAnalysis entity, and the type of its primary key is Long.

    // We can add custom query methods here if needed, for example:
    // List<SentimentAnalysis> findByPolarityGreaterThan(Double polarity);
}
