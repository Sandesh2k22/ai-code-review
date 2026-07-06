package com.codereview.api.service;

import com.codereview.engine.analyzer.RuleEngine;
import com.codereview.engine.model.AnalysisReport;
import com.codereview.engine.model.IssueType;
import com.codereview.engine.parser.JavaASTParser;
import com.codereview.engine.parser.SourceParseException;
import com.codereview.engine.util.RuleConfig;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AnalysisServiceTest {

    private final AnalysisService service =
            new AnalysisService(new JavaASTParser(), new RuleEngine(RuleConfig.defaults()));

    @Test
    void analysesValidSourceAndReportsIssues() {
        String src = "class T { void m(){ for(int i=0;i<3;i++){ for(int j=0;j<3;j++){ int x=i+j; } } } }";
        AnalysisReport report = service.analyze("T.java", src);

        assertEquals("T.java", report.getFileName());
        assertTrue(report.getIssues().stream()
                .anyMatch(i -> i.getType() == IssueType.NESTED_LOOP));
    }

    @Test
    void blankFileNameDefaultsToInputJava() {
        AnalysisReport report = service.analyze("  ", "class T {}");
        assertEquals("input.java", report.getFileName());
    }

    @Test
    void invalidSourceThrowsSourceParseException() {
        assertThrows(SourceParseException.class,
                () -> service.analyze("Bad.java", "class T { this is not java "));
    }
}
