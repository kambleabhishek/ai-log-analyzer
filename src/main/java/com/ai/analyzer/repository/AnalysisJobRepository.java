package com.ai.analyzer.repository;

import com.ai.analyzer.model.AnalysisJob;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;

@Repository
public interface AnalysisJobRepository extends JpaRepository<AnalysisJob, Long> {
    Optional<AnalysisJob> findByJobId(String jobId);
    List<AnalysisJob> findByUserIdOrderByCreatedAtDesc(Long userId);
}

