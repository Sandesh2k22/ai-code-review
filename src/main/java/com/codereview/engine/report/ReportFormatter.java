package com.codereview.engine.report;

import com.codereview.engine.model.AnalysisReport;

public interface ReportFormatter {

    String format(AnalysisReport report);
}
