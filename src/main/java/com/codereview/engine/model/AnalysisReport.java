package com.codereview.engine.model;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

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

    public Map<Severity, Long> getCountsBySeverity() {
        Map<Severity, Long> counts = new EnumMap<>(Severity.class);
        for (Issue issue : issues) {
            counts.merge(issue.getSeverity(), 1L, Long::sum);
        }
        return counts;
    }
}
