package com.codereview.engine.report;

import com.codereview.engine.model.AnalysisReport;
import com.codereview.engine.model.Issue;
import com.codereview.engine.model.IssueType;
import com.codereview.engine.model.Severity;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonReportFormatterTest {

    private final JsonReportFormatter formatter = new JsonReportFormatter();
    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void serialisesReportToStructuredJson() throws Exception {
        AnalysisReport report = new AnalysisReport("Demo.java", List.of(
                new Issue("Demo.java", "Demo", "process", IssueType.HARDCODED_SECRET, Severity.HIGH, 3)
        ));

        JsonNode json = mapper.readTree(formatter.format(report));

        assertEquals("Demo.java", json.get("fileName").asText());
        assertEquals(1, json.get("totalIssues").asInt());
        assertEquals(1, json.get("countsBySeverity").get("HIGH").asInt());

        JsonNode issue = json.get("issues").get(0);
        assertEquals("HARDCODED_SECRET", issue.get("type").asText());
        assertEquals("HIGH", issue.get("severity").asText());
        assertEquals("process", issue.get("methodName").asText());
        assertEquals(3, issue.get("line").asInt());
    }

    @Test
    void emptyReportIsValidJson() throws Exception {
        JsonNode json = mapper.readTree(formatter.format(new AnalysisReport("Clean.java", List.of())));
        assertEquals(0, json.get("totalIssues").asInt());
        assertTrue(json.get("issues").isEmpty());
    }
}
