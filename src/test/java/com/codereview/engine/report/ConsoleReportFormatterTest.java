package com.codereview.engine.report;

import com.codereview.engine.model.AnalysisReport;
import com.codereview.engine.model.Issue;
import com.codereview.engine.model.IssueType;
import com.codereview.engine.model.Severity;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ConsoleReportFormatterTest {

    private final ConsoleReportFormatter formatter = new ConsoleReportFormatter();

    @Test
    void rendersHeaderIssueAndSummary() {
        AnalysisReport report = new AnalysisReport("Demo.java", List.of(
                new Issue("Demo.java", "Demo", "process", IssueType.NESTED_LOOP, Severity.HIGH, 5)
        ));

        String out = formatter.format(report);

        assertTrue(out.contains("====== CODE REVIEW REPORT ======"));
        assertTrue(out.contains("Nested Loop Detected"));
        assertTrue(out.contains("Summary: 1 issue(s)"));
        assertTrue(out.contains("HIGH=1"));
        assertTrue(out.contains("================================"));
    }

    @Test
    void rendersCleanMessageWhenNoIssues() {
        String out = formatter.format(new AnalysisReport("Clean.java", List.of()));
        assertTrue(out.contains("No code quality issues found"));
        assertTrue(out.contains("Summary: 0 issues"));
    }
}
