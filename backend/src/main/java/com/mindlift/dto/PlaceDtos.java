package com.mindlift.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public final class PlaceDtos {

    private PlaceDtos() {
    }

    public record NearbyRequest(
            @NotNull Double lat,
            @NotNull Double lng,
            Integer radius
    ) {
    }

    public record PlaceResponse(
            String id,
            String name,
            double lat,
            double lng
    ) {
    }

    public record ReviewRequest(
            String placeId,
            @NotBlank String placeName,
            @NotBlank String reviewText,
            @Min(1) @Max(5) int rating
    ) {
    }

    public record ReviewResponse(
            Long id,
            String placeId,
            String placeName,
            String username,
            String reviewText,
            int rating
    ) {
    }
}
