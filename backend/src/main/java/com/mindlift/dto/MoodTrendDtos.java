package com.mindlift.dto;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public final class MoodTrendDtos {

    private MoodTrendDtos() {
    }

    public record MoodPoint(
            Instant recordedAt,
            String mood,
            String source
    ) {
    }

    public record TrendResponse(
            List<MoodPoint> history,
            Map<String, Long> counts,
            String currentMood
    ) {
    }

    public record PredictResponse(
            String predictedMood,
            String insight,
            boolean usedAi
    ) {
    }
}
