package com.mindlift.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class MoodService {

    private static final Logger log = LoggerFactory.getLogger(MoodService.class);
    private static final Set<String> VALID_MOODS = Set.of("happy", "sad", "fear", "angry");
    private static final Pattern MOOD_PATTERN = Pattern.compile("\\b(happy|sad|fear|angry)\\b");

    private final String apiKey;
    private final String baseUrl;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient httpClient = HttpClient.newHttpClient();

    public MoodService(
            @Value("${mindlift.openai.api-key:}") String apiKey,
            @Value("${mindlift.openai.base-url}") String baseUrl
    ) {
        this.apiKey = apiKey == null ? "" : apiKey.trim();
        this.baseUrl = baseUrl;
    }

    public String predictMood(String diaryText) {
        if (!apiKey.isBlank()) {
            try {
                return predictWithOpenAi(diaryText);
            } catch (Exception ex) {
                log.warn("OpenAI mood prediction failed, using heuristic: {}", ex.getMessage());
            }
        } else {
            log.warn("OpenAI API key is empty, using heuristic mood detection");
        }
        return predictWithHeuristic(diaryText);
    }

    private String predictWithOpenAi(String diaryText) throws Exception {
        String body = objectMapper.writeValueAsString(Map.of(
                "model", "gpt-4o-mini",
                "temperature", 0,
                "messages", List.of(
                        Map.of("role", "system", "content",
                                "You are a mood predictor. Reply with exactly one lowercase word: happy, sad, fear, or angry. No punctuation."),
                        Map.of("role", "user", "content",
                                "Predict my mood from this diary entry: " + diaryText)
                )
        ));

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/chat/completions"))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() >= 300) {
            throw new IllegalStateException("HTTP " + response.statusCode() + ": " + response.body());
        }

        JsonNode root = objectMapper.readTree(response.body());
        String raw = root.path("choices").path(0).path("message").path("content").asText("");
        String mood = parseMood(raw);
        if (mood != null) {
            return mood;
        }
        throw new IllegalStateException("Unexpected OpenAI mood response: " + raw);
    }

    private String parseMood(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String normalized = raw.trim().toLowerCase(Locale.ROOT).replaceAll("[^a-z]", " ");
        Matcher matcher = MOOD_PATTERN.matcher(normalized);
        if (matcher.find()) {
            return matcher.group(1);
        }
        if (VALID_MOODS.contains(normalized)) {
            return normalized;
        }
        return null;
    }

    private String predictWithHeuristic(String diaryText) {
        String text = diaryText.toLowerCase(Locale.ROOT);
        if (text.matches(".*\\b(angry|mad|furious|annoyed|生气|愤怒|恼火)\\b.*")) {
            return "angry";
        }
        if (text.matches(".*\\b(sad|lonely|depressed|cry|tears|terrible|miserable|难过|悲伤|孤独|沮丧)\\b.*")) {
            return "sad";
        }
        if (text.matches(".*\\b(fear|scared|anxious|worried|nervous|害怕|焦虑|担心|恐惧)\\b.*")) {
            return "fear";
        }
        if (text.matches(".*\\b(happy|glad|joy|great|wonderful|开心|高兴|快乐)\\b.*")) {
            return "happy";
        }
        return "happy";
    }
}
