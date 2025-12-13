package com.ai.analyzer.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;

@Configuration
public class PGVectorConfig {
    
    @Bean
    public String initializePGVectorExtension(DataSource dataSource) {
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        try {
            // Enable pgvector extension if not already enabled
            jdbcTemplate.execute("CREATE EXTENSION IF NOT EXISTS vector");
        } catch (Exception e) {
            // Extension might already exist or database might not support it
            // Log the error but don't fail startup
            System.err.println("Warning: Could not create pgvector extension: " + e.getMessage());
        }
        return "pgvector_initialized";
    }
}

