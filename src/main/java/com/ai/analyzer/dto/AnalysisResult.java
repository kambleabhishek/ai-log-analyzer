package com.ai.analyzer.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnalysisResult {
    private String error;
    private String rootCause;
    private String fix;
    private String severity;
    private List<Integer> lines;
}

