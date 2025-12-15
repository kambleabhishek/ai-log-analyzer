package com.ai.analyzer.repository;

import com.ai.analyzer.entity.UsageRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface UsageRecordRepository extends JpaRepository<UsageRecord, Long> {
    List<UsageRecord> findByUserIdOrderByCreatedAtDesc(Long userId);
    
    @Query("SELECT SUM(u.tokensUsed) FROM UsageRecord u WHERE u.user.id = :userId " +
           "AND u.createdAt >= :startDate AND u.createdAt <= :endDate")
    Long sumTokensByUserIdAndDateRange(@Param("userId") Long userId,
                                       @Param("startDate") LocalDateTime startDate,
                                       @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT SUM(u.cost) FROM UsageRecord u WHERE u.user.id = :userId " +
           "AND u.createdAt >= :startDate AND u.createdAt <= :endDate")
    Double sumCostByUserIdAndDateRange(@Param("userId") Long userId,
                                       @Param("startDate") LocalDateTime startDate,
                                       @Param("endDate") LocalDateTime endDate);
}










