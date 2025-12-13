package com.ai.analyzer.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UploadResponse {
    private Long fileId;
    private String filename;
    private Long fileSize;
    private String preview; // First 500 chars
}

