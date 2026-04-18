package com.frauddetection.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.frauddetection.dto.TransactionRequest;
import com.frauddetection.ml.TransactionFeatures;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Comparator;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class LLMExplanationService {

    @Value("${groq.api.key}")
    private String groqApiKey;

    @Value("${groq.api.url:https://api.groq.com/openai/v1/chat/completions}")
    private String groqApiUrl;

    @Value("${groq.model:llama-3.3-70b-versatile}")
    private String groqModel;

    private final ObjectMapper objectMapper;
    private final HttpClient httpClient = HttpClient.newHttpClient();

    public String explain(TransactionRequest txn, double score, TransactionFeatures features) {
        String prompt = buildPrompt(txn, score, features);
        try {
            String requestBody = objectMapper.writeValueAsString(Map.of(
                    "model", groqModel,
                    "messages", new Object[]{Map.of("role", "user", "content", prompt)},
                    "max_tokens", 512,
                    "temperature", 0.3
            ));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(groqApiUrl))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + groqApiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                log.error("Groq API error {}: {}", response.statusCode(), response.body());
                return "LLM explanation unavailable (API error).";
            }

            JsonNode root = objectMapper.readTree(response.body());
            return root.path("choices").get(0).path("message").path("content").asText();

        } catch (Exception e) {
            log.error("LLM explanation failed: {}", e.getMessage());
            return "LLM explanation unavailable.";
        }
    }

    private String buildPrompt(TransactionRequest txn, double score, TransactionFeatures features) {
        // Top 6 features sorted by descending value for context
        String topFeatures = features.toMap().entrySet().stream()
                .sorted(Comparator.comparingDouble((Map.Entry<String, Double> e) -> Math.abs(e.getValue())).reversed())
                .limit(6)
                .map(e -> String.format("  %s: %.4f", e.getKey(), e.getValue()))
                .collect(Collectors.joining("\n"));

        return String.format("""
                You are an AML (Anti-Money Laundering) analyst assistant.

                A transaction has been scored by an Isolation Forest model.
                Anomaly score: %.4f  (0 = normal, 1 = highly anomalous)

                Transaction details:
                - ID: %s
                - Amount: $%.2f
                - Sender: %s
                - Receiver: %s
                - Country: %s
                - Category: %s
                - Timestamp: %s

                Top contributing features:
                %s

                Explain in 3-5 sentences:
                1. Which features are most anomalous and why.
                2. What laundering pattern this might resemble (smurfing, layering, structuring, round-tripping).
                3. Any factors that increase or decrease concern.

                Be concise and factual. Do not make definitive conclusions.
                """,
                score,
                txn.getTxnId(),
                txn.getAmount(),
                txn.getSender(),
                txn.getReceiver(),
                txn.getCountry(),
                txn.getCategory(),
                txn.getTimestamp(),
                topFeatures
        );
    }
}
