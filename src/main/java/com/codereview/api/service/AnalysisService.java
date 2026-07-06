package com.codereview.api.service;

import com.codereview.engine.analyzer.RuleEngine;
import com.codereview.engine.model.AnalysisReport;
import com.codereview.engine.model.Issue;
import com.codereview.engine.parser.JavaASTParser;
import com.github.javaparser.ast.CompilationUnit;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Application service that ties parsing and rule evaluation together and returns
 * a rendered-format-agnostic {@link AnalysisReport}.
 */
@Service
public class AnalysisService {

    private static final String DEFAULT_NAME = "input.java";

    private final JavaASTParser parser;
    private final RuleEngine engine;

    public AnalysisService(JavaASTParser parser, RuleEngine engine) {
        this.parser = parser;
        this.engine = engine;
    }

    /**
     * Analyses a Java source string.
     *
     * @param fileName logical name for the source (may be {@code null}/blank)
     * @param source   Java source code
     * @return the analysis report
     * @throws com.codereview.engine.parser.SourceParseException if the source is invalid
     */
    public AnalysisReport analyze(String fileName, String source) {
        String name = (fileName == null || fileName.isBlank()) ? DEFAULT_NAME : fileName;
        CompilationUnit cu = parser.parse(source);
        List<Issue> issues = engine.execute(cu, name);
        return new AnalysisReport(name, issues);
    }
}
