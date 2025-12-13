package com.ai.analyzer.service;

import com.ai.analyzer.dto.AnalysisResult;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.theokanning.openai.completion.chat.ChatCompletionRequest;
import com.theokanning.openai.completion.chat.ChatMessage;
import com.theokanning.openai.completion.chat.ChatMessageRole;
import com.theokanning.openai.service.OpenAiService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class OpenAIService {

    private final OpenAiService openAiService;
    private final ObjectMapper objectMapper;

    @Value("${app.openai.model}")
    private String model;

    @Value("${app.openai.temperature}")
    private Double temperature;

    @Value("${app.openai.max-tokens}")
    private Integer maxTokens;

    public OpenAIService(@Value("${app.openai.api-key}") String apiKey) {
        this.openAiService = new OpenAiService(apiKey);
        this.objectMapper = new ObjectMapper();
    }

    public AnalysisResult analyzeLogChunk(String chunkText, List<String> similarChunks) {
        try {
            String systemPrompt = "You are an expert log analyzer. Analyze the provided log chunk and return a JSON object with the following structure: " +
                    "{\"error\": \"description of error if any\", \"root_cause\": \"root cause analysis\", " +
                    "\"fix\": \"suggested fix\", \"severity\": \"LOW|MEDIUM|HIGH|CRITICAL\", " +
                    "\"lines\": [line numbers where issues occur]}. " +
                    "If no error is found, set error to empty string and severity to LOW.";

            StringBuilder userPrompt = new StringBuilder("Analyze this log chunk:\n\n" + chunkText);
            
            if (!similarChunks.isEmpty()) {
                userPrompt.append("\n\nSimilar errors found in past logs:\n");
                for (int i = 0; i < similarChunks.size(); i++) {
                    userPrompt.append("\n").append(i + 1).append(". ").append(similarChunks.get(i));
                }
            }

            List<ChatMessage> messages = new ArrayList<>();
            messages.add(new ChatMessage(ChatMessageRole.SYSTEM.value(), systemPrompt));
            messages.add(new ChatMessage(ChatMessageRole.USER.value(), userPrompt.toString()));

            ChatCompletionRequest request = ChatCompletionRequest.builder()
                    .model(model)
                    .messages(messages)
                    .temperature(temperature)
                    .maxTokens(maxTokens)
                    .build();

            String response = openAiService.createChatCompletion(request)
                    .getChoices()
                    .get(0)
                    .getMessage()
                    .getContent();

            // Extract JSON from response (handle markdown code blocks)
            String jsonContent = response.trim();
            if (jsonContent.startsWith("```json")) {
                jsonContent = jsonContent.substring(7);
            }
            if (jsonContent.startsWith("```")) {
                jsonContent = jsonContent.substring(3);
            }
            if (jsonContent.endsWith("```")) {
                jsonContent = jsonContent.substring(0, jsonContent.length() - 3);
            }
            jsonContent = jsonContent.trim();

            return objectMapper.readValue(jsonContent, AnalysisResult.class);
        } catch (Exception e) {
            throw new RuntimeException("Failed to analyze log chunk: " + e.getMessage(), e);
        }
    }

    public String generateEmbedding(String text) {
        try {
            com.theokanning.openai.embedding.EmbeddingRequest request = 
                com.theokanning.openai.embedding.EmbeddingRequest.builder()
                    .model("text-embedding-3-small")
                    .input(text)
                    .build();

            List<Double> embedding = openAiService.createEmbeddings(request)
                    .getData()
                    .get(0)
                    .getEmbedding();

            // Convert to PGVector format: [0.1,0.2,0.3,...]
            StringBuilder vector = new StringBuilder("[");
            for (int i = 0; i < embedding.size(); i++) {
                if (i > 0) vector.append(",");
                vector.append(embedding.get(i));
            }
            vector.append("]");
            return vector.toString();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate embedding: " + e.getMessage(), e);
        }
    }
}

