package com.codereview.engine.report;

import com.codereview.engine.model.AnalysisReport;
import com.codereview.engine.model.Issue;
import com.codereview.engine.model.Severity;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * Renders a human-readable console report. Preserves the original report layout
 * (header / issue lines / divider) and adds a one-line severity summary.
 */
public class ConsoleReportFormatter implements ReportFormatter {

    @Override
    public String format(AnalysisReport report) {
        StringBuilder sb = new StringBuilder();
        sb.append("\n====== CODE REVIEW REPORT ======\n\n");

        if (report.getIssues().isEmpty()) {
            sb.append("No code quality issues found 👍\n");
        } else {
            for (Issue issue : report.getIssues()) {
                sb.append(issue).append('\n');
            }
        }

        sb.append('\n').append(summaryLine(report)).append('\n');
        sb.append("================================");
        return sb.toString();
    }

    private String summaryLine(AnalysisReport report) {
        int total = report.getTotalIssues();
        if (total == 0) {
            return "Summary: 0 issues";
        }
        Map<Severity, Long> counts = report.getCountsBySeverity();
        String breakdown = counts.entrySet().stream()
                .map(e -> e.getKey() + "=" + e.getValue())
                .collect(Collectors.joining(", "));
        return "Summary: " + total + " issue(s) [" + breakdown + "]";
    }
}
