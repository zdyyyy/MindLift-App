package com.mindlift.dto;

public final class MusicDtos {

    private MusicDtos() {
    }

    public record GenreResponse(Long id, String name, String coverUrl) {
    }

    public record SongResponse(
            Long id,
            String title,
            String artist,
            Long genreId,
            String url,
            String coverUrl
    ) {
    }

    public record RecommendationResponse(
            String mood,
            java.util.List<GenreResponse> recommendedGenres
    ) {
    }
}
