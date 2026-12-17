package com.codereview.ai.service;

import com.codereview.ai.AiService;
import com.codereview.engine.model.Issue;
import com.codereview.persistence.entity.AiReview;
import com.codereview.persistence.entity.Analysis;
import com.codereview.persistence.repository.AiReviewRepository;
import com.codereview.persistence.repository.IssueRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Service
public class AiReviewService {

    private static final Logger logger = LoggerFactory.getLogger(AiReviewService.class);

    @Autowired
    private AiService aiService;

    @Autowired
    private AiReviewRepository aiReviewRepository;

    @Autowired
    private IssueRepository issueRepository;

    public AiReview generateAiReview(Analysis analysis, String repositoryPath) {
        logger.info("Generating AI review for analysis {}", analysis.getId());

        AiReview aiReview = new AiReview();
        aiReview.setAnalysisId(analysis.getId());

        try {
            List<Issue> issues = getIssuesForAnalysis(analysis);
            
            if (!issues.isEmpty()) {
                String summary = aiService.generateSummary(issues);
                aiReview.setSummary(summary);

                Issue firstIssue = issues.get(0);
                String codeSnippet = getCodeSnippet(repositoryPath, firstIssue.getFileName(), firstIssue.getLine());
                
                if (codeSnippet != null) {
                    String bugExplanation = aiService.generateBugExplanation(codeSnippet, firstIssue);
                    aiReview.setBugExplanation(bugExplanation);

                    String optimizationSuggestions = aiService.generateOptimizationSuggestions(codeSnippet);
                    aiReview.setOptimizationSuggestion(optimizationSuggestions);

                    String securityReview = aiService.generateSecurityReview(codeSnippet);
                    aiReview.setSecurityExplanation(securityReview);
                }

                aiReview.setQualityScore(calculateQualityScore(issues));
            }

            aiReviewRepository.save(aiReview);
            logger.info("AI review generated successfully for analysis {}", analysis.getId());
            
            return aiReview;
        } catch (Exception e) {
            logger.error("Failed to generate AI review for analysis {}", analysis.getId(), e);
            aiReview.setSummary("Error generating AI review: " + e.getMessage());
            aiReviewRepository.save(aiReview);
            return aiReview;
        }
    }

    private List<Issue> getIssuesForAnalysis(Analysis analysis) {
        return issueRepository.findByAnalysisId(analysis.getId()).stream()
                .map(dbIssue -> new Issue(
                        dbIssue.getFileName(),
                        "",
                        "",
                        dbIssue.getIssueType(),
                        dbIssue.getSeverity(),
                        dbIssue.getLineNumber()
                ))
                .toList();
    }

    private String getCodeSnippet(String repositoryPath, String fileName, Integer lineNumber) throws IOException {
        Path filePath = Path.of(repositoryPath, fileName);
        if (!Files.exists(filePath)) {
            logger.warn("File not found: {}", filePath);
            return null;
        }

        List<String> lines = Files.readAllLines(filePath);
        int startLine = Math.max(0, lineNumber - 5);
        int endLine = Math.min(lines.size(), lineNumber + 5);

        StringBuilder sb = new StringBuilder();
        for (int i = startLine; i < endLine; i++) {
            sb.append(String.format("%d: %s\n", i + 1, lines.get(i)));
        }

        return sb.toString();
    }

    private int calculateQualityScore(List<Issue> issues) {
        if (issues.isEmpty()) {
            return 100;
        }

        int score = 100;
        for (Issue issue : issues) {
            switch (issue.getSeverity()) {
                case CRITICAL -> score -= 20;
                case HIGH -> score -= 10;
                case MEDIUM -> score -= 5;
                case LOW -> score -= 2;
            }
        }

        return Math.max(0, score);
    }
}
