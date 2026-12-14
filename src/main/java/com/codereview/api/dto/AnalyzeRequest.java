package com.codereview.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public class AnalyzeRequest {

    @Schema(description = "Logical file name for the source", example = "Demo.java")
    private String fileName;

    @Schema(description = "Java source code to analyse", requiredMode = Schema.RequiredMode.REQUIRED,
            example = "class Demo { void run(){ for(int i=0;i<10;i++){ for(int j=0;j<10;j++){} } } }")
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
