package sentiment_analysis_using_springBoot.example.sentiment_dashboard.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import sentiment_analysis_using_springBoot.example.sentiment_dashboard.dto.SentimentDto;
import sentiment_analysis_using_springBoot.example.sentiment_dashboard.dto.SentimentDto;
import sentiment_analysis_using_springBoot.example.sentiment_dashboard.model.SentimentAnalysis;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import sentiment_analysis_using_springBoot.example.sentiment_dashboard.repository.SentimentAnalysisRepository;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.concurrent.TimeUnit;

@Service
public class SentimentService {

    private static final Logger logger = LoggerFactory.getLogger(SentimentService.class);

    @Autowired
    private SentimentAnalysisRepository repository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public SentimentAnalysis analyzeAndSave(String text) {
        Process process = null;
        try {
            // CRITICAL: Ensure the command is correct for your system.
            // For Windows, it might be "py" or the full path to python.exe
            // For Linux/macOS, "python3" is often required instead of "python".
            ProcessBuilder processBuilder = new ProcessBuilder("python", "analyze.py", text);

            // This is the most reliable way to capture all output, including errors.
            processBuilder.redirectErrorStream(true);

            process = processBuilder.start();

            // Read the output from the script
            StringBuilder output = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line);
                }
            }

            // Add a timeout to prevent the application from hanging indefinitely
            boolean finished = process.waitFor(10, TimeUnit.SECONDS);

            if (!finished) {
                process.destroy();
                throw new RuntimeException("Python script timed out after 10 seconds.");
            }

            int exitCode = process.exitValue();
            logger.info("Python script for text '{}' finished with exit code: {}. Output: {}", text, exitCode, output.toString());

            if (exitCode != 0) {
                // Now, the 'output' variable will contain the actual error from Python.
                throw new RuntimeException("Python script execution failed: " + output.toString());
            }

            // Check for empty output, which can happen if the script runs but prints nothing
            if (output.length() == 0) {
                throw new RuntimeException("Python script returned an empty output.");
            }

            SentimentDto dto = objectMapper.readValue(output.toString(), SentimentDto.class);

            SentimentAnalysis analysis = new SentimentAnalysis();
            analysis.setText(dto.getText());
            analysis.setPolarity(dto.getPolarity());
            analysis.setSubjectivity(dto.getSubjectivity());

            return repository.save(analysis);

        } catch (Exception e) {
            logger.error("An exception occurred during sentiment analysis process", e);
            // Re-throw the specific message to be sent to the frontend.
            throw new RuntimeException(e.getMessage());
        } finally {
            if (process != null) {
                process.destroy();
            }
        }
    }

    public Page<SentimentAnalysis> getHistory(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("analyzedAt").descending());
        return repository.findAll(pageable);
    }
}
