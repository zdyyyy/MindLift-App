package com.mindlift.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mindlift.config.MindliftProperties;
import com.mindlift.dto.PlaceDtos;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Service
public class PlacesService {

    private final String apiKey;
    private final ObjectMapper objectMapper;
    private final WebClient webClient;

    public PlacesService(
            WebClient.Builder webClientBuilder,
            MindliftProperties properties,
            ObjectMapper objectMapper
    ) {
        this.apiKey = properties.getGoogle().getMapsApiKey() == null ? "" : properties.getGoogle().getMapsApiKey().trim();
        this.objectMapper = objectMapper;
        this.webClient = webClientBuilder.build();
    }

    public List<PlaceDtos.PlaceResponse> searchNearbyGyms(double lat, double lng, int radius) {
        if (!apiKey.isBlank()) {
            try {
                return searchWithGoogle(lat, lng, radius);
            } catch (Exception ignored) {
                // fall through to demo data
            }
        }
        return demoPlaces(lat, lng);
    }

    private List<PlaceDtos.PlaceResponse> searchWithGoogle(double lat, double lng, int radius) throws Exception {
        String location = lat + "," + lng;
        String url = "https://maps.googleapis.com/maps/api/place/nearbysearch/json?location="
                + URLEncoder.encode(location, StandardCharsets.UTF_8)
                + "&radius=" + radius
                + "&type=gym"
                + "&key=" + URLEncoder.encode(apiKey, StandardCharsets.UTF_8);

        try {
            String responseBody = webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
            JsonNode results = objectMapper.readTree(responseBody).path("results");
            List<PlaceDtos.PlaceResponse> places = new ArrayList<>();
            for (JsonNode node : results) {
                places.add(new PlaceDtos.PlaceResponse(
                        node.path("place_id").asText(),
                        node.path("name").asText(),
                        node.path("geometry").path("location").path("lat").asDouble(),
                        node.path("geometry").path("location").path("lng").asDouble()
                ));
            }
            return places;
        } catch (WebClientResponseException ex) {
            throw new IllegalStateException("Google Places call failed: HTTP " + ex.getStatusCode().value(), ex);
        }
    }

    private List<PlaceDtos.PlaceResponse> demoPlaces(double lat, double lng) {
        return List.of(
                new PlaceDtos.PlaceResponse("demo-1", "Mindful Motion Studio", lat + 0.01, lng + 0.01),
                new PlaceDtos.PlaceResponse("demo-2", "Harmony Fitness Center", lat - 0.008, lng + 0.012),
                new PlaceDtos.PlaceResponse("demo-3", "Serenity Yoga & Gym", lat + 0.005, lng - 0.009)
        );
    }
}
