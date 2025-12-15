package com.ai.analyzer.service;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
public class LogParsingService {

    private static final int MAX_LINES = 200;

    /**
     * Reads the log file from disk and extracts relevant content.
     * <p>
     * Rules:
     * - Consider only the last 200 lines of the file
     * - From those lines, select ones containing "ERROR", "Exception", or "WARN" (case-insensitive)
     * - If no such lines are found, return the last 200 lines as a fallback
     */
    public List<String> extractRelevantLines(Path logPath) {
        if (logPath == null) {
            return Collections.emptyList();
        }

        List<String> allLines;
        try {
            allLines = Files.readAllLines(logPath);
        } catch (IOException e) {
            // For the MVP we keep the behavior simple: propagate as a runtime exception
            throw new RuntimeException("Failed to read log file: " + logPath, e);
        }

        if (allLines.isEmpty()) {
            return Collections.emptyList();
        }

        int totalLines = allLines.size();
        int fromIndex = Math.max(0, totalLines - MAX_LINES);
        List<String> lastLines = allLines.subList(fromIndex, totalLines);

        List<String> matchingLines = lastLines.stream()
                .filter(this::isRelevantLine)
                .collect(Collectors.toList());

        // If no matching lines are found, fall back to returning the last 200 lines
        return matchingLines.isEmpty() ? lastLines : matchingLines;
    }

    private boolean isRelevantLine(String line) {
        if (line == null) {
            return false;
        }
        String lower = line.toLowerCase(Locale.ROOT);
        return lower.contains("error") || lower.contains("exception") || lower.contains("warn");
    }
}
