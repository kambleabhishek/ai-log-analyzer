package com.ai.analyzer.controller;

import com.ai.analyzer.entity.LogFile;
import com.ai.analyzer.service.LogFileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/logs")
@RequiredArgsConstructor
public class LogUploadController {
    
    private final LogFileService logFileService;
    
    @PostMapping("/upload")
    public ResponseEntity<?> uploadFile(
            @RequestParam("file") MultipartFile file,
            Authentication authentication) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            LogFile logFile = logFileService.saveFile(file, userId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("id", logFile.getId());
            response.put("filename", logFile.getFilename());
            response.put("fileSize", logFile.getFileSize());
            response.put("status", logFile.getStatus());
            response.put("uploadedAt", logFile.getUploadedAt());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", e.getMessage()));
        }
    }
    
    @GetMapping
    public ResponseEntity<?> getUserFiles(Authentication authentication) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            List<LogFile> files = logFileService.getUserFiles(userId);
            
            List<Map<String, Object>> fileList = files.stream()
                .map(file -> {
                    Map<String, Object> fileMap = new HashMap<>();
                    fileMap.put("id", file.getId());
                    fileMap.put("filename", file.getFilename());
                    fileMap.put("fileSize", file.getFileSize());
                    fileMap.put("status", file.getStatus());
                    fileMap.put("uploadedAt", file.getUploadedAt());
                    return fileMap;
                })
                .toList();
            
            return ResponseEntity.ok(fileList);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", e.getMessage()));
        }
    }
    
    @GetMapping("/{fileId}")
    public ResponseEntity<?> getFile(
            @PathVariable Long fileId,
            Authentication authentication) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            LogFile logFile = logFileService.getFileById(fileId, userId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("id", logFile.getId());
            response.put("filename", logFile.getFilename());
            response.put("fileSize", logFile.getFileSize());
            response.put("status", logFile.getStatus());
            response.put("uploadedAt", logFile.getUploadedAt());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", e.getMessage()));
        }
    }
}










