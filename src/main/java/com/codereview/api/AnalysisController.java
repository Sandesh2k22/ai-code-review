package com.codereview.api;

import com.codereview.api.dto.AnalyzeRequest;
import com.codereview.api.service.AnalysisService;
import com.codereview.engine.model.AnalysisReport;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** REST endpoints for on-demand code analysis. */
@RestController
@RequestMapping("/api/v1")
public class AnalysisController {

    private final AnalysisService analysisService;

    public AnalysisController(AnalysisService analysisService) {
        this.analysisService = analysisService;
    }

    /**
     * Analyses a Java source snippet and returns a structured report.
     *
     * @return {@code 200} with the {@link AnalysisReport}; {@code 400} if the
     *         request is invalid or the source cannot be parsed.
     */
    @PostMapping("/analyze")
    public AnalysisReport analyze(@Valid @RequestBody AnalyzeRequest request) {
        return analysisService.analyze(request.getFileName(), request.getSource());
    }
}
