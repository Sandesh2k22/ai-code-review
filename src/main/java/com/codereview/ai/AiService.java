package com.codereview.ai;

import com.codereview.engine.model.Issue;

import java.util.List;

public interface AiService {

    String generateCodeReview(String code, String fileName);

    String generateBugExplanation(String code, Issue issue);

    String generateOptimizationSuggestions(String code);

    String generateSecurityReview(String code);

    String generateSummary(List<Issue> issues);
}
