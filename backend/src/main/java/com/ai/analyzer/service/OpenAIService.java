package com.ai.analyzer.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class OpenAIService {
    
    private final String apiKey;
    private final String baseUrl;
    private final String model;
    private final WebClient webClient;
    private final ObjectMapper objectMapper;
    
    public OpenAIService(@Value("${openai.api-key}") String apiKey,
                        @Value("${openai.base-url}") String baseUrl,
                        @Value("${openai.model}") String model) {
        this.apiKey = apiKey;
        this.baseUrl = baseUrl;
        this.model = model;
        this.objectMapper = new ObjectMapper();
        this.webClient = WebClient.builder()
            .baseUrl(baseUrl)
            .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
            .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
            .build();
    }
    
    public List<Double> createEmbedding(String text) {
        Map<String, Object> request = new HashMap<>();
        request.put("model", "text-embedding-ada-002");
        request.put("input", text);
        
        try {
            String response = webClient.post()
                .uri("/embeddings")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(String.class)
                .block();
            
            JsonNode jsonNode = objectMapper.readTree(response);
            JsonNode embeddingNode = jsonNode.get("data").get(0).get("embedding");
            
            return objectMapper.convertValue(embeddingNode, 
                objectMapper.getTypeFactory().constructCollectionType(List.class, Double.class));
        } catch (Exception e) {
            throw new RuntimeException("Failed to create embedding", e);
        }
    }
    
    public String generateCompletion(String prompt, String context) {
        Map<String, Object> request = new HashMap<>();
        request.put("model", model);
        request.put("messages", List.of(
            Map.of("role", "system", "content", "You are a helpful assistant that analyzes log files."),
            Map.of("role", "user", "content", "Context: " + context + "\n\nQuestion: " + prompt)
        ));
        request.put("temperature", 0.7);
        request.put("max_tokens", 2000);
        
        try {
            String response = webClient.post()
                .uri("/chat/completions")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(String.class)
                .block();
            
            JsonNode jsonNode = objectMapper.readTree(response);
            return jsonNode.get("choices").get(0).get("message").get("content").asText();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate completion", e);
        }
    }
    
    public Map<String, Object> getUsageStats(String response) {
        // Parse token usage from OpenAI response
        Map<String, Object> stats = new HashMap<>();
        // This would need to be extracted from the actual API response
        stats.put("tokensUsed", 0);
        stats.put("cost", 0.0);
        return stats;
    }
}

