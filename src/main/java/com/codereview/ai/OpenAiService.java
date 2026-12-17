package com.codereview.ai;

import com.codereview.engine.model.Issue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@ConditionalOnProperty(name = "ai.provider", havingValue = "openai")
public class OpenAiService implements AiService {

    private static final Logger logger = LoggerFactory.getLogger(OpenAiService.class);

    private final String apiKey;
    private final String model;

    public OpenAiService(
            @Value("${ai.openai.api-key}") String apiKey,
            @Value("${ai.openai.model:gpt-4}") String model) {
        this.apiKey = apiKey;
        this.model = model;
        logger.warn("OpenAI service is not yet implemented. This is a stub implementation.");
    }

    @Override
    public String generateCodeReview(String code, String fileName) {
        return "OpenAI integration not yet implemented. Please configure a valid AI provider.";
    }

    @Override
    public String generateBugExplanation(String code, Issue issue) {
        return "OpenAI integration not yet implemented. Please configure a valid AI provider.";
    }

    @Override
    public String generateOptimizationSuggestions(String code) {
        return "OpenAI integration not yet implemented. Please configure a valid AI provider.";
    }

    @Override
    public String generateSecurityReview(String code) {
        return "OpenAI integration not yet implemented. Please configure a valid AI provider.";
    }

    @Override
    public String generateSummary(List<Issue> issues) {
        return "OpenAI integration not yet implemented. Please configure a valid AI provider.";
    }
}
