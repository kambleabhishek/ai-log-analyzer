package com.ai.analyzer.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LogFileDto {
    private Long id;
    private String filename;
    private Long fileSize;
    private LocalDateTime uploadedAt;
}

