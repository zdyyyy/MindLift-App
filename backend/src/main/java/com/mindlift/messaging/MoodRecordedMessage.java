package com.mindlift.messaging;

import java.time.Instant;

public record MoodRecordedMessage(
        Long entryId,
        String username,
        String mood,
        String source,
        Instant recordedAt
) {
}
