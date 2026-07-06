package com.codereview.engine.report;

import com.codereview.engine.model.AnalysisReport;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

/**
 * Serialises an {@link AnalysisReport} to pretty-printed JSON. This is the
 * machine-readable format consumed by downstream services (REST responses,
 * PR-comment builders, dashboards).
 */
public class JsonReportFormatter implements ReportFormatter {

    private final ObjectMapper mapper;

    public JsonReportFormatter() {
        this.mapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
    }

    @Override
    public String format(AnalysisReport report) {
        try {
            return mapper.writeValueAsString(report);
        } catch (JsonProcessingException e) {
            // Serialising our own immutable model should never fail; treat as a bug.
            throw new IllegalStateException("Failed to serialise analysis report to JSON", e);
        }
    }
}
