package com.codereview.engine.report;

import com.codereview.engine.model.AnalysisReport;

/** Renders an {@link AnalysisReport} into a specific textual representation. */
public interface ReportFormatter {

    /** Produces the fully rendered report as a string ready to be written out. */
    String format(AnalysisReport report);
}
