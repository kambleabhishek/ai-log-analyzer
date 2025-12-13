package com.ai.analyzer.service;

import com.ai.analyzer.model.User;
import com.ai.analyzer.repository.UsageRecordRepository;
import com.ai.analyzer.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class UsageService {

    @Autowired
    private UsageRecordRepository usageRecordRepository;

    @Autowired
    private UserRepository userRepository;

    @Value("${app.limits.free-tier-mb}")
    private Long freeTierLimitMB;

    public void checkUsageLimit(Long userId, Long bytesToAdd) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getPlan() == User.Plan.PRO) {
            return; // Pro users have unlimited usage
        }

        LocalDateTime now = LocalDateTime.now();
        Long currentUsage = usageRecordRepository.getTotalUsageForMonth(
                userId, now.getYear(), now.getMonthValue());

        Long limitBytes = freeTierLimitMB * 1024 * 1024;

        if (currentUsage + bytesToAdd > limitBytes) {
            throw new RuntimeException("Usage limit exceeded. Free tier allows " + 
                    freeTierLimitMB + "MB per month. Upgrade to Pro for unlimited usage.");
        }
    }

    public void recordUsage(Long userId, Long bytes) {
        LocalDateTime now = LocalDateTime.now();
        var record = usageRecordRepository.findByUserIdAndYearAndMonth(
                userId, now.getYear(), now.getMonthValue());

        if (record.isPresent()) {
            var existing = record.get();
            existing.setBytesUsed(existing.getBytesUsed() + bytes);
            usageRecordRepository.save(existing);
        } else {
            var newRecord = com.ai.analyzer.model.UsageRecord.builder()
                    .userId(userId)
                    .bytesUsed(bytes)
                    .year(now.getYear())
                    .month(now.getMonthValue())
                    .build();
            usageRecordRepository.save(newRecord);
        }
    }

    public Long getCurrentMonthUsage(Long userId) {
        LocalDateTime now = LocalDateTime.now();
        return usageRecordRepository.getTotalUsageForMonth(
                userId, now.getYear(), now.getMonthValue());
    }
}

