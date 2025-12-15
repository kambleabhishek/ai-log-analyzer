package com.ai.analyzer.repository;

import com.ai.analyzer.entity.AnalysisJob;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AnalysisJobRepository extends JpaRepository<AnalysisJob, Long> {
    List<AnalysisJob> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<AnalysisJob> findByLogFileId(Long logFileId);
    Optional<AnalysisJob> findByIdAndUserId(Long id, Long userId);
}










