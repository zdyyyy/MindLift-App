package com.mindlift.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

public final class DiaryDtos {

    private DiaryDtos() {
    }

    public record DiaryAppendRequest(@NotBlank String text) {
    }

    public record DiaryEntryResponse(LocalDate date, String content) {
    }

    public record MoodResponse(String mood) {
    }
}
