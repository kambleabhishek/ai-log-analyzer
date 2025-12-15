package com.ai.analyzer.repository;

import com.ai.analyzer.entity.ChunkEmbedding;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChunkEmbeddingRepository extends JpaRepository<ChunkEmbedding, Long> {
    List<ChunkEmbedding> findByLogFileIdOrderByChunkIndex(Long logFileId);
    
    @Query(value = "SELECT * FROM chunk_embeddings WHERE log_file_id = :logFileId " +
                   "ORDER BY embedding <-> CAST(:queryEmbedding AS vector) LIMIT :limit",
           nativeQuery = true)
    List<ChunkEmbedding> findSimilarChunks(@Param("logFileId") Long logFileId,
                                          @Param("queryEmbedding") String queryEmbedding,
                                          @Param("limit") int limit);
}










