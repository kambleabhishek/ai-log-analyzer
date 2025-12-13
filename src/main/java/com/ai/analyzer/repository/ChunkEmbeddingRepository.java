package com.ai.analyzer.repository;

import com.ai.analyzer.model.ChunkEmbedding;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ChunkEmbeddingRepository extends JpaRepository<ChunkEmbedding, Long> {
    List<ChunkEmbedding> findByLogFileId(Long logFileId);
    
    @Query(value = "SELECT * FROM chunk_embeddings " +
           "WHERE embedding <-> CAST(:embedding AS vector) < :threshold " +
           "ORDER BY embedding <-> CAST(:embedding AS vector) " +
           "LIMIT :limit", nativeQuery = true)
    List<ChunkEmbedding> findSimilarEmbeddings(
        @Param("embedding") String embedding,
        @Param("threshold") Double threshold,
        @Param("limit") Integer limit
    );
}

