package com.ai.analyzer.service;

import com.ai.analyzer.dto.AnalysisResult;
import com.ai.analyzer.model.AnalysisJob;
import com.ai.analyzer.model.LogFile;
import com.ai.analyzer.repository.AnalysisJobRepository;
import com.ai.analyzer.repository.LogFileRepository;
import com.ai.analyzer.service.SSEService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class AnalyzeService {

    @Autowired
    private AnalysisJobRepository analysisJobRepository;

    @Autowired
    private LogFileRepository logFileRepository;

    @Autowired
    private OpenAIService openAIService;

    @Autowired
    private EmbeddingService embeddingService;

    @Autowired
    private SSEService sseService;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${app.limits.chunk-size}")
    private Integer chunkSize;

    public String createAnalysisJob(Long fileId, Long userId) {
        String jobId = UUID.randomUUID().toString();

        AnalysisJob job = AnalysisJob.builder()
                .jobId(jobId)
                .logFileId(fileId)
                .userId(userId)
                .status(AnalysisJob.JobStatus.PENDING)
                .build();

        analysisJobRepository.save(job);

        // Start async processing
        processAnalysisJob(jobId);

        return jobId;
    }

    @Async("taskExecutor")
    public void processAnalysisJob(String jobId) {
        AnalysisJob job = analysisJobRepository.findByJobId(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));

        try {
            job.setStatus(AnalysisJob.JobStatus.PROCESSING);
            analysisJobRepository.save(job);
            sseService.sendProgress(jobId, "Starting analysis...");

            LogFile logFile = logFileRepository.findById(job.getLogFileId())
                    .orElseThrow(() -> new RuntimeException("File not found"));

            String content = logFile.getContent();
            List<String> chunks = chunkContent(content);
            sseService.sendProgress(jobId, "Split into " + chunks.size() + " chunks");

            List<AnalysisResult> results = new ArrayList<>();

            for (int i = 0; i < chunks.size(); i++) {
                String chunk = chunks.get(i);
                sseService.sendProgress(jobId, "Analyzing chunk " + (i + 1) + "/" + chunks.size());

                // Generate embedding and find similar chunks
                String embedding = openAIService.generateEmbedding(chunk);
                List<String> similarChunks = embeddingService.findSimilarChunks(embedding, 3);

                // Analyze chunk
                AnalysisResult result = openAIService.analyzeLogChunk(chunk, similarChunks);
                results.add(result);

                // Save embedding
                embeddingService.saveEmbedding(logFile.getId(), job.getUserId(), i, chunk);
            }

            sseService.sendProgress(jobId, "Analysis complete!");

            // Combine results
            AnalysisResult combinedResult = combineResults(results);
            String resultJson = objectMapper.writeValueAsString(combinedResult);

            job.setStatus(AnalysisJob.JobStatus.COMPLETED);
            job.setResult(resultJson);
            job.setCompletedAt(java.time.LocalDateTime.now());
            analysisJobRepository.save(job);

            sseService.sendProgress(jobId, "DONE");
            sseService.complete(jobId, resultJson);

        } catch (Exception e) {
            job.setStatus(AnalysisJob.JobStatus.FAILED);
            job.setErrorMessage(e.getMessage());
            analysisJobRepository.save(job);
            sseService.sendError(jobId, e.getMessage());
        }
    }

    private List<String> chunkContent(String content) {
        List<String> chunks = new ArrayList<>();
        int length = content.length();
        int start = 0;

        while (start < length) {
            int end = Math.min(start + chunkSize, length);
            // Try to break at newline
            if (end < length) {
                int lastNewline = content.lastIndexOf('\n', end);
                if (lastNewline > start) {
                    end = lastNewline + 1;
                }
            }
            chunks.add(content.substring(start, end));
            start = end;
        }

        return chunks;
    }

    private AnalysisResult combineResults(List<AnalysisResult> results) {
        // Combine all results, prioritizing higher severity
        AnalysisResult combined = AnalysisResult.builder()
                .error("")
                .rootCause("")
                .fix("")
                .severity("LOW")
                .lines(new ArrayList<>())
                .build();

        List<String> errors = new ArrayList<>();
        List<String> rootCauses = new ArrayList<>();
        List<String> fixes = new ArrayList<>();
        List<Integer> allLines = new ArrayList<>();

        for (AnalysisResult result : results) {
            if (result.getError() != null && !result.getError().isEmpty()) {
                errors.add(result.getError());
            }
            if (result.getRootCause() != null && !result.getRootCause().isEmpty()) {
                rootCauses.add(result.getRootCause());
            }
            if (result.getFix() != null && !result.getFix().isEmpty()) {
                fixes.add(result.getFix());
            }
            if (result.getLines() != null) {
                allLines.addAll(result.getLines());
            }

            // Update severity to highest
            String severity = result.getSeverity();
            if (severity != null) {
                int currentLevel = getSeverityLevel(combined.getSeverity());
                int resultLevel = getSeverityLevel(severity);
                if (resultLevel > currentLevel) {
                    combined.setSeverity(severity);
                }
            }
        }

        combined.setError(String.join("; ", errors));
        combined.setRootCause(String.join("; ", rootCauses));
        combined.setFix(String.join("; ", fixes));
        combined.setLines(allLines.stream().distinct().sorted().toList());

        return combined;
    }

    private int getSeverityLevel(String severity) {
        return switch (severity != null ? severity.toUpperCase() : "LOW") {
            case "CRITICAL" -> 4;
            case "HIGH" -> 3;
            case "MEDIUM" -> 2;
            default -> 1;
        };
    }

    public AnalysisJob getJobByJobId(String jobId) {
        return analysisJobRepository.findByJobId(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));
    }
}

