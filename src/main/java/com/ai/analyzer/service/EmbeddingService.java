package com.ai.analyzer.service;

import com.ai.analyzer.model.ChunkEmbedding;
import com.ai.analyzer.repository.ChunkEmbeddingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EmbeddingService {

    @Autowired
    private ChunkEmbeddingRepository chunkEmbeddingRepository;

    @Autowired
    private OpenAIService openAIService;

    public void saveEmbedding(Long logFileId, Long userId, Integer chunkIndex, String chunkText) {
        String embedding = openAIService.generateEmbedding(chunkText);

        ChunkEmbedding chunkEmbedding = ChunkEmbedding.builder()
                .logFileId(logFileId)
                .userId(userId)
                .chunkIndex(chunkIndex)
                .chunkText(chunkText)
                .embedding(embedding)
                .build();

        chunkEmbeddingRepository.save(chunkEmbedding);
    }

    public List<String> findSimilarChunks(String embedding, int limit) {
        List<ChunkEmbedding> similar = chunkEmbeddingRepository.findSimilarEmbeddings(
                embedding, 0.5, limit);

        return similar.stream()
                .map(ChunkEmbedding::getChunkText)
                .collect(Collectors.toList());
    }
}

