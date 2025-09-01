package sentiment_analysis_using_springBoot.example.sentiment_dashboard;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * The @SpringBootApplication annotation is crucial.
 * It automatically scans for components (like @RestController)
 * in this package and all its sub-packages.
 */
@SpringBootApplication
public class SentimentDashboardApplication {

	public static void main(String[] args) {
		SpringApplication.run(SentimentDashboardApplication.class, args);
	}
}
