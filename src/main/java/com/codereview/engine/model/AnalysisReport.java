package com.codereview.engine.model;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * The outcome of analysing a single source file: the file's name, the issues
 * found, and derived summary statistics.
 *
 * <p>This is the transport object between the analysis engine and any renderer
 * (console, JSON, REST response, PR comment). Keeping it separate from the
 * rendering keeps the engine output format-agnostic.
 */
public final class AnalysisReport {

    private final String fileName;
    private final List<Issue> issues;

    public AnalysisReport(String fileName, List<Issue> issues) {
        this.fileName = fileName;
        this.issues = List.copyOf(issues);
    }

    public String getFileName() {
        return fileName;
    }

    public List<Issue> getIssues() {
        return issues;
    }

    public int getTotalIssues() {
        return issues.size();
    }

    /** Number of issues per {@link Severity}, ordered by the enum's declaration. */
    public Map<Severity, Long> getCountsBySeverity() {
        Map<Severity, Long> counts = new EnumMap<>(Severity.class);
        for (Issue issue : issues) {
            counts.merge(issue.getSeverity(), 1L, Long::sum);
        }
        return counts;
    }
}
