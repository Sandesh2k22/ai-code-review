package com.codereview.api.service;

import com.codereview.engine.analyzer.RuleEngine;
import com.codereview.engine.model.AnalysisReport;
import com.codereview.engine.model.Issue;
import com.codereview.engine.parser.JavaASTParser;
import com.github.javaparser.ast.CompilationUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AnalysisService {

    private static final Logger logger = LoggerFactory.getLogger(AnalysisService.class);
    private static final String DEFAULT_NAME = "input.java";

    private final JavaASTParser parser;
    private final RuleEngine engine;

    public AnalysisService(JavaASTParser parser, RuleEngine engine) {
        this.parser = parser;
        this.engine = engine;
    }

    @Cacheable(value = "analysisResults", key = "#source.hashCode()")
    public AnalysisReport analyze(String fileName, String source) {
        logger.info("Analyzing source code for file: {}", fileName);
        String name = (fileName == null || fileName.isBlank()) ? DEFAULT_NAME : fileName;
        CompilationUnit cu = parser.parse(source);
        List<Issue> issues = engine.execute(cu, name);
        AnalysisReport report = new AnalysisReport(name, issues);
        logger.info("Analysis complete. Total issues: {}", report.getTotalIssues());
        return report;
    }
}
