package com.ai.analyzer.repository;

import com.ai.analyzer.model.UsageRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UsageRecordRepository extends JpaRepository<UsageRecord, Long> {
    @Query("SELECT COALESCE(SUM(u.bytesUsed), 0) FROM UsageRecord u " +
           "WHERE u.userId = :userId AND u.year = :year AND u.month = :month")
    Long getTotalUsageForMonth(@Param("userId") Long userId, 
                                @Param("year") Integer year, 
                                @Param("month") Integer month);
    
    Optional<UsageRecord> findByUserIdAndYearAndMonth(Long userId, Integer year, Integer month);
}

