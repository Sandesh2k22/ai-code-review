package com.codereview.ai;

import com.codereview.engine.model.Issue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@ConditionalOnProperty(name = "ai.provider", havingValue = "gemini")
public class GeminiService implements AiService {

    private static final Logger logger = LoggerFactory.getLogger(GeminiService.class);

    private final String apiKey;
    private final String model;

    public GeminiService(
            @Value("${ai.gemini.api-key}") String apiKey,
            @Value("${ai.gemini.model:gemini-pro}") String model) {
        this.apiKey = apiKey;
        this.model = model;
        logger.warn("Gemini service is not yet implemented. This is a stub implementation.");
    }

    @Override
    public String generateCodeReview(String code, String fileName) {
        return "Gemini integration not yet implemented. Please configure a valid AI provider.";
    }

    @Override
    public String generateBugExplanation(String code, Issue issue) {
        return "Gemini integration not yet implemented. Please configure a valid AI provider.";
    }

    @Override
    public String generateOptimizationSuggestions(String code) {
        return "Gemini integration not yet implemented. Please configure a valid AI provider.";
    }

    @Override
    public String generateSecurityReview(String code) {
        return "Gemini integration not yet implemented. Please configure a valid AI provider.";
    }

    @Override
    public String generateSummary(List<Issue> issues) {
        return "Gemini integration not yet implemented. Please configure a valid AI provider.";
    }
}
