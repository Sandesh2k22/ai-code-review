package com.codereview.api.dto;

import jakarta.validation.constraints.NotBlank;

/** Request body for {@code POST /api/v1/analyze}. */
public class AnalyzeRequest {

    /** Optional logical file name for the source (defaults to {@code input.java}). */
    private String fileName;

    /** Java source code to analyse. Required. */
    @NotBlank(message = "source must not be blank")
    private String source;

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }
}
