package com.ai.analyzer.service;

import com.ai.analyzer.entity.AnalysisJob;
import com.ai.analyzer.entity.ChunkEmbedding;
import com.ai.analyzer.entity.LogFile;
import com.ai.analyzer.entity.UsageRecord;
import com.ai.analyzer.entity.User;
import com.ai.analyzer.repository.AnalysisJobRepository;
import com.ai.analyzer.repository.ChunkEmbeddingRepository;
import com.ai.analyzer.repository.LogFileRepository;
import com.ai.analyzer.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalyzeService {
    
    private final AnalysisJobRepository analysisJobRepository;
    private final LogFileRepository logFileRepository;
    private final ChunkEmbeddingRepository chunkEmbeddingRepository;
    private final UserRepository userRepository;
    private final OpenAIService openAIService;
    private final UsageService usageService;
    
    @Transactional
    public AnalysisJob createAnalysisJob(Long logFileId, String query, Long userId) {
        LogFile logFile = logFileRepository.findById(logFileId)
            .orElseThrow(() -> new RuntimeException("Log file not found"));
        
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        if (!logFile.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized access");
        }
        
        AnalysisJob job = new AnalysisJob();
        job.setLogFile(logFile);
        job.setUser(user);
        job.setQuery(query);
        job.setStatus(AnalysisJob.JobStatus.PENDING);
        
        return analysisJobRepository.save(job);
    }
    
    @Transactional
    public AnalysisJob processAnalysis(Long jobId, Long userId) {
        AnalysisJob job = analysisJobRepository.findByIdAndUserId(jobId, userId)
            .orElseThrow(() -> new RuntimeException("Analysis job not found"));
        
        if (job.getStatus() != AnalysisJob.JobStatus.PENDING) {
            throw new RuntimeException("Job is not in pending status");
        }
        
        job.setStatus(AnalysisJob.JobStatus.PROCESSING);
        analysisJobRepository.save(job);
        
        try {
            // Get query embedding
            List<Double> queryEmbedding = openAIService.createEmbedding(job.getQuery());
            String queryEmbeddingStr = queryEmbedding.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));
            
            // Find similar chunks
            List<ChunkEmbedding> similarChunks = chunkEmbeddingRepository
                .findSimilarChunks(job.getLogFile().getId(), 
                    "[" + queryEmbeddingStr + "]", 5);
            
            // Build context from similar chunks
            String context = similarChunks.stream()
                .map(ChunkEmbedding::getContent)
                .collect(Collectors.joining("\n\n"));
            
            // If no embeddings exist, read file content
            if (context.isEmpty()) {
                try {
                    String fileContent = Files.readString(Paths.get(job.getLogFile().getFilePath()));
                    context = fileContent.substring(0, Math.min(8000, fileContent.length()));
                } catch (Exception e) {
                    throw new RuntimeException("Failed to read file content", e);
                }
            }
            
            // Generate analysis
            String result = openAIService.generateCompletion(job.getQuery(), context);
            job.setResult(result);
            job.setStatus(AnalysisJob.JobStatus.COMPLETED);
            
            // Record usage
            usageService.recordUsage(userId, UsageRecord.ActionType.ANALYSIS, 
                openAIService.getUsageStats(result));
            
        } catch (Exception e) {
            job.setStatus(AnalysisJob.JobStatus.FAILED);
            job.setErrorMessage(e.getMessage());
        }
        
        return analysisJobRepository.save(job);
    }
    
    public List<AnalysisJob> getUserAnalysisJobs(Long userId) {
        return analysisJobRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }
    
    public AnalysisJob getAnalysisJob(Long jobId, Long userId) {
        return analysisJobRepository.findByIdAndUserId(jobId, userId)
            .orElseThrow(() -> new RuntimeException("Analysis job not found"));
    }
}

