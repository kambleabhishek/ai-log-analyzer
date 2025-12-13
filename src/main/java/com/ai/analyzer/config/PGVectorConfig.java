package com.ai.analyzer.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EnableJpaRepositories(basePackages = "com.ai.analyzer.repository")
public class PGVectorConfig {
    // PGVector is enabled via PostgreSQL extension in Flyway migrations
}

