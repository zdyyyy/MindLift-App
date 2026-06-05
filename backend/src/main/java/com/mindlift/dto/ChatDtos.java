package com.mindlift.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.Instant;
import java.util.List;

public final class ChatDtos {

    private ChatDtos() {
    }

    public record SendRequest(@NotBlank String message) {
    }

    public record MessageItem(
            String role,
            String content,
            Instant createdAt
    ) {
    }

    public record SendResponse(
            String reply,
            List<MessageItem> recent
    ) {
    }

    public record HistoryResponse(List<MessageItem> messages) {
    }
}
