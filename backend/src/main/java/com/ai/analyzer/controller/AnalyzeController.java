package com.ai.analyzer.controller;

import com.ai.analyzer.entity.AnalysisJob;
import com.ai.analyzer.service.AnalyzeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/analyze")
@RequiredArgsConstructor
public class AnalyzeController {
    
    private final AnalyzeService analyzeService;
    
    @PostMapping
    public ResponseEntity<?> createAnalysis(
            @RequestBody Map<String, Object> request,
            Authentication authentication) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            Long logFileId = Long.parseLong(request.get("logFileId").toString());
            String query = request.get("query").toString();
            
            AnalysisJob job = analyzeService.createAnalysisJob(logFileId, query, userId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("id", job.getId());
            response.put("status", job.getStatus());
            response.put("query", job.getQuery());
            response.put("createdAt", job.getCreatedAt());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", e.getMessage()));
        }
    }
    
    @PostMapping("/{jobId}/process")
    public ResponseEntity<?> processAnalysis(
            @PathVariable Long jobId,
            Authentication authentication) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            AnalysisJob job = analyzeService.processAnalysis(jobId, userId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("id", job.getId());
            response.put("status", job.getStatus());
            response.put("result", job.getResult());
            response.put("errorMessage", job.getErrorMessage());
            response.put("completedAt", job.getCompletedAt());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", e.getMessage()));
        }
    }
    
    @GetMapping
    public ResponseEntity<?> getUserAnalysisJobs(Authentication authentication) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            List<AnalysisJob> jobs = analyzeService.getUserAnalysisJobs(userId);
            
            List<Map<String, Object>> jobList = jobs.stream()
                .map(job -> {
                    Map<String, Object> jobMap = new HashMap<>();
                    jobMap.put("id", job.getId());
                    jobMap.put("query", job.getQuery());
                    jobMap.put("status", job.getStatus());
                    jobMap.put("result", job.getResult());
                    jobMap.put("createdAt", job.getCreatedAt());
                    jobMap.put("completedAt", job.getCompletedAt());
                    return jobMap;
                })
                .toList();
            
            return ResponseEntity.ok(jobList);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", e.getMessage()));
        }
    }
    
    @GetMapping("/{jobId}")
    public ResponseEntity<?> getAnalysisJob(
            @PathVariable Long jobId,
            Authentication authentication) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            AnalysisJob job = analyzeService.getAnalysisJob(jobId, userId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("id", job.getId());
            response.put("query", job.getQuery());
            response.put("status", job.getStatus());
            response.put("result", job.getResult());
            response.put("errorMessage", job.getErrorMessage());
            response.put("createdAt", job.getCreatedAt());
            response.put("completedAt", job.getCompletedAt());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/logs/{logFileId}/explain")
    public ResponseEntity<?> explainLogFile(
            @PathVariable Long logFileId,
            Authentication authentication) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            String explanation = analyzeService.explainLogFile(logFileId, userId);
            return ResponseEntity.ok(Map.of(
                "logFileId", logFileId,
                "explanation", explanation
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", e.getMessage()));
        }
    }
}










