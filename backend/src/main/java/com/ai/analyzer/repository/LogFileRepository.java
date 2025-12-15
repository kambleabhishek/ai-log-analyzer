package com.ai.analyzer.repository;

import com.ai.analyzer.entity.LogFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LogFileRepository extends JpaRepository<LogFile, Long> {
    List<LogFile> findByUserIdOrderByUploadedAtDesc(Long userId);
    List<LogFile> findByUserIdAndStatus(Long userId, LogFile.FileStatus status);
}










