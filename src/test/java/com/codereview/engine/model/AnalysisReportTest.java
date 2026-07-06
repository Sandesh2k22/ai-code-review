package com.codereview.engine.model;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AnalysisReportTest {

    private Issue issue(IssueType type, Severity severity) {
        return new Issue("T.java", "T", "m", type, severity, 1);
    }

    @Test
    void summarisesCountsBySeverity() {
        AnalysisReport report = new AnalysisReport("T.java", List.of(
                issue(IssueType.GOD_CLASS, Severity.HIGH),
                issue(IssueType.NESTED_LOOP, Severity.HIGH),
                issue(IssueType.MAGIC_NUMBER, Severity.LOW)
        ));

        assertEquals(3, report.getTotalIssues());
        Map<Severity, Long> counts = report.getCountsBySeverity();
        assertEquals(2L, counts.get(Severity.HIGH));
        assertEquals(1L, counts.get(Severity.LOW));
    }

    @Test
    void issuesListIsImmutable() {
        AnalysisReport report = new AnalysisReport("T.java", List.of());
        assertThrows(UnsupportedOperationException.class,
                () -> report.getIssues().add(issue(IssueType.LONG_METHOD, Severity.MEDIUM)));
    }
}
