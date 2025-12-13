package com.ai.analyzer.service;

import com.ai.analyzer.dto.LogFileDto;
import com.ai.analyzer.dto.UploadResponse;
import com.ai.analyzer.model.LogFile;
import com.ai.analyzer.repository.LogFileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class LogFileService {

    @Autowired
    private LogFileRepository logFileRepository;

    @Autowired
    private UsageService usageService;

    public UploadResponse uploadFile(MultipartFile file, Long userId) throws IOException {
        String content = new String(file.getBytes(), StandardCharsets.UTF_8);
        long fileSize = file.getSize();

        // Check usage limits
        usageService.checkUsageLimit(userId, fileSize);

        LogFile logFile = LogFile.builder()
                .filename(file.getOriginalFilename())
                .fileSize(fileSize)
                .content(content)
                .userId(userId)
                .build();

        logFile = logFileRepository.save(logFile);

        // Record usage
        usageService.recordUsage(userId, fileSize);

        String preview = content.length() > 500 ? content.substring(0, 500) + "..." : content;

        return UploadResponse.builder()
                .fileId(logFile.getId())
                .filename(logFile.getFilename())
                .fileSize(logFile.getFileSize())
                .preview(preview)
                .build();
    }

    public LogFile getFileById(Long fileId) {
        return logFileRepository.findById(fileId)
                .orElseThrow(() -> new RuntimeException("File not found"));
    }

    public List<LogFileDto> getUserFiles(Long userId) {
        return logFileRepository.findByUserIdOrderByUploadedAtDesc(userId)
                .stream()
                .map(file -> LogFileDto.builder()
                        .id(file.getId())
                        .filename(file.getFilename())
                        .fileSize(file.getFileSize())
                        .uploadedAt(file.getUploadedAt())
                        .build())
                .collect(Collectors.toList());
    }
}

