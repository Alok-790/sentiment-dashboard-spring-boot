// src/main/java/com/example/sentimentdashboard/controller/SentimentController.java
package sentiment_analysis_using_springBoot.example.sentiment_dashboard.controller;

import sentiment_analysis_using_springBoot.example.sentiment_dashboard.dto.ErrorResponse;
import sentiment_analysis_using_springBoot.example.sentiment_dashboard.model.SentimentAnalysis;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentiment_analysis_using_springBoot.example.sentiment_dashboard.service.SentimentService;

import java.util.Map;

@RestController
// THIS IS THE MOST IMPORTANT LINE. IT MUST BE EXACTLY THIS.
@RequestMapping("/api/sentiment")
@CrossOrigin(origins = "*")
public class SentimentController {

    @Autowired
    private SentimentService sentimentService;

    // This maps the POST request to /api/sentiment/analyze
    @PostMapping("/analyze")
    public ResponseEntity<?> analyzeSentiment(@RequestBody Map<String, String> payload) {
        String text = payload.get("text");
        if (text == null || text.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(new ErrorResponse("Text cannot be empty."));
        }
        try {
            SentimentAnalysis result = sentimentService.analyzeAndSave(text);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse(e.getMessage()));
        }
    }

    // This maps the GET request to /api/sentiment/history
    @GetMapping("/history")
    public ResponseEntity<Page<SentimentAnalysis>> getHistory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        Page<SentimentAnalysis> historyPage = sentimentService.getHistory(page, size);
        return ResponseEntity.ok(historyPage);
    }
}
