package com.codereview.persistence.entity;

import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "ai_reviews")
@EntityListeners(AuditingEntityListener.class)
public class AiReview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "analysis_id", nullable = false)
    private Long analysisId;

    @Column(name = "bug_explanation", columnDefinition = "TEXT")
    private String bugExplanation;

    @Column(name = "optimization_suggestion", columnDefinition = "TEXT")
    private String optimizationSuggestion;

    @Column(name = "clean_code_recommendation", columnDefinition = "TEXT")
    private String cleanCodeRecommendation;

    @Column(name = "security_explanation", columnDefinition = "TEXT")
    private String securityExplanation;

    @Column(name = "performance_improvement", columnDefinition = "TEXT")
    private String performanceImprovement;

    @Column(name = "complexity_analysis", columnDefinition = "TEXT")
    private String complexityAnalysis;

    @Column(name = "readability_score")
    private Integer readabilityScore;

    @Column(name = "maintainability_score")
    private Integer maintainabilityScore;

    @Column(name = "architecture_recommendation", columnDefinition = "TEXT")
    private String architectureRecommendation;

    @Column(name = "summary", columnDefinition = "TEXT")
    private String summary;

    @Column(name = "quality_score")
    private Integer qualityScore;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public AiReview() {
    }

    public AiReview(Long analysisId) {
        this.analysisId = analysisId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAnalysisId() {
        return analysisId;
    }

    public void setAnalysisId(Long analysisId) {
        this.analysisId = analysisId;
    }

    public String getBugExplanation() {
        return bugExplanation;
    }

    public void setBugExplanation(String bugExplanation) {
        this.bugExplanation = bugExplanation;
    }

    public String getOptimizationSuggestion() {
        return optimizationSuggestion;
    }

    public void setOptimizationSuggestion(String optimizationSuggestion) {
        this.optimizationSuggestion = optimizationSuggestion;
    }

    public String getCleanCodeRecommendation() {
        return cleanCodeRecommendation;
    }

    public void setCleanCodeRecommendation(String cleanCodeRecommendation) {
        this.cleanCodeRecommendation = cleanCodeRecommendation;
    }

    public String getSecurityExplanation() {
        return securityExplanation;
    }

    public void setSecurityExplanation(String securityExplanation) {
        this.securityExplanation = securityExplanation;
    }

    public String getPerformanceImprovement() {
        return performanceImprovement;
    }

    public void setPerformanceImprovement(String performanceImprovement) {
        this.performanceImprovement = performanceImprovement;
    }

    public String getComplexityAnalysis() {
        return complexityAnalysis;
    }

    public void setComplexityAnalysis(String complexityAnalysis) {
        this.complexityAnalysis = complexityAnalysis;
    }

    public Integer getReadabilityScore() {
        return readabilityScore;
    }

    public void setReadabilityScore(Integer readabilityScore) {
        this.readabilityScore = readabilityScore;
    }

    public Integer getMaintainabilityScore() {
        return maintainabilityScore;
    }

    public void setMaintainabilityScore(Integer maintainabilityScore) {
        this.maintainabilityScore = maintainabilityScore;
    }

    public String getArchitectureRecommendation() {
        return architectureRecommendation;
    }

    public void setArchitectureRecommendation(String architectureRecommendation) {
        this.architectureRecommendation = architectureRecommendation;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public Integer getQualityScore() {
        return qualityScore;
    }

    public void setQualityScore(Integer qualityScore) {
        this.qualityScore = qualityScore;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
