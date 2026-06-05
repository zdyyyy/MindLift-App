package com.mindlift.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.mindlift.config.MindliftProperties;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Component
public class OpenAiClient {

    private final String apiKey;
    private final WebClient webClient;
    private final ObjectMapper objectMapper;

    public OpenAiClient(
            WebClient.Builder webClientBuilder,
            MindliftProperties properties,
            ObjectMapper objectMapper
    ) {
        MindliftProperties.OpenAi openai = properties.getOpenai();
        this.apiKey = openai.getApiKey() == null ? "" : openai.getApiKey().trim();
        this.objectMapper = objectMapper;
        this.webClient = webClientBuilder
                .baseUrl(openai.getBaseUrl())
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    public boolean isConfigured() {
        return !apiKey.isBlank();
    }

    public String chatCompletion(List<Map<String, String>> messages) {
        ObjectNode root = objectMapper.createObjectNode();
        root.put("model", "gpt-4o-mini");
        root.put("temperature", 0.7);
        ArrayNode msgArray = root.putArray("messages");
        for (Map<String, String> msg : messages) {
            ObjectNode node = msgArray.addObject();
            node.put("role", msg.get("role"));
            node.put("content", msg.get("content"));
        }

        try {
            String responseBody = webClient.post()
                    .uri("/chat/completions")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                    .bodyValue(root)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
            JsonNode body = objectMapper.readTree(responseBody);
            return body.path("choices").path(0).path("message").path("content").asText("").trim();
        } catch (WebClientResponseException ex) {
            throw new IllegalStateException("HTTP " + ex.getStatusCode().value() + ": " + ex.getResponseBodyAsString(), ex);
        } catch (Exception ex) {
            throw new IllegalStateException("OpenAI request failed", ex);
        }
    }
}
