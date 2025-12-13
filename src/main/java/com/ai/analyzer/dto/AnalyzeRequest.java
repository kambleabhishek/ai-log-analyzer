package com.ai.analyzer.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AnalyzeRequest {
    @NotNull(message = "File ID is required")
    private Long fileId;
}

