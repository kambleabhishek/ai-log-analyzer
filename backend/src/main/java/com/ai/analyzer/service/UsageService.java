package com.ai.analyzer.service;

import com.ai.analyzer.entity.UsageRecord;
import com.ai.analyzer.entity.User;
import com.ai.analyzer.repository.UsageRecordRepository;
import com.ai.analyzer.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UsageService {
    
    private final UsageRecordRepository usageRecordRepository;
    private final UserRepository userRepository;
    
    @Transactional
    public void recordUsage(Long userId, UsageRecord.ActionType actionType, Map<String, Object> stats) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        UsageRecord record = new UsageRecord();
        record.setUser(user);
        record.setActionType(actionType);
        
        if (stats != null) {
            record.setTokensUsed((Integer) stats.getOrDefault("tokensUsed", 0));
            record.setCost((Double) stats.getOrDefault("cost", 0.0));
        }
        
        usageRecordRepository.save(record);
    }
    
    public List<UsageRecord> getUserUsage(Long userId) {
        return usageRecordRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }
    
    public Map<String, Object> getUserUsageStats(Long userId, LocalDateTime startDate, LocalDateTime endDate) {
        Long totalTokens = usageRecordRepository.sumTokensByUserIdAndDateRange(userId, startDate, endDate);
        Double totalCost = usageRecordRepository.sumCostByUserIdAndDateRange(userId, startDate, endDate);
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalTokens", totalTokens != null ? totalTokens : 0);
        stats.put("totalCost", totalCost != null ? totalCost : 0.0);
        stats.put("startDate", startDate);
        stats.put("endDate", endDate);
        
        return stats;
    }
}

