package com.ai.analyzer.controller;

import com.ai.analyzer.dto.AnalyzeRequest;
import com.ai.analyzer.dto.AnalyzeResponse;
import com.ai.analyzer.model.AnalysisJob;
import com.ai.analyzer.service.AnalyzeService;
import com.ai.analyzer.service.AuthService;
import com.ai.analyzer.service.SSEService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/analyze")
@CrossOrigin(origins = "*")
public class AnalyzeController {

    @Autowired
    private AnalyzeService analyzeService;

    @Autowired
    private AuthService authService;

    @Autowired
    private SSEService sseService;

    @PostMapping
    public ResponseEntity<AnalyzeResponse> createAnalysis(
            @Valid @RequestBody AnalyzeRequest request,
            Authentication authentication) {
        String email = ((UserDetails) authentication.getPrincipal()).getUsername();
        Long userId = authService.getUserByEmail(email).getId();

        String jobId = analyzeService.createAnalysisJob(request.getFileId(), userId);

        return ResponseEntity.ok(AnalyzeResponse.builder()
                .jobId(jobId)
                .status("PENDING")
                .build());
    }

    @GetMapping(value = "/stream/{jobId}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamAnalysis(@PathVariable String jobId) {
        return sseService.createEmitter(jobId);
    }

    @GetMapping("/{jobId}")
    public ResponseEntity<AnalysisJob> getAnalysisResult(@PathVariable String jobId) {
        AnalysisJob job = analyzeService.getJobByJobId(jobId);
        return ResponseEntity.ok(job);
    }
}

