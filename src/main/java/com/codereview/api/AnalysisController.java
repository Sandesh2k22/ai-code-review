package com.codereview.api;

import com.codereview.api.dto.AnalyzeRequest;
import com.codereview.api.service.AnalysisService;
import com.codereview.engine.model.AnalysisReport;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** REST endpoints for on-demand code analysis. */
@RestController
@RequestMapping("/api/v1")
@Tag(name = "Analysis", description = "On-demand static analysis of Java source")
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
    @Operation(summary = "Analyse a Java source snippet",
            description = "Parses the supplied source and applies all rules, returning "
                    + "the issues found plus a severity summary.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Analysis report produced"),
            @ApiResponse(responseCode = "400", description = "Invalid request or unparseable source")
    })
    @PostMapping("/analyze")
    public AnalysisReport analyze(@Valid @RequestBody AnalyzeRequest request) {
        return analysisService.analyze(request.getFileName(), request.getSource());
    }
}
