package com.mindlift.dto;

import jakarta.validation.constraints.NotBlank;

public final class AuthDtos {

    private AuthDtos() {
    }

    public record SignUpRequest(
            @NotBlank String firstName,
            @NotBlank String lastName,
            @NotBlank String email,
            @NotBlank String username,
            @NotBlank String password
    ) {
    }

    public record LoginRequest(
            @NotBlank String username,
            @NotBlank String password
    ) {
    }

    public record AuthResponse(
            String token,
            String username,
            String firstName,
            String lastName,
            String mood
    ) {
    }

    public record UserProfile(
            String username,
            String firstName,
            String lastName,
            String email,
            String mood
    ) {
    }
}
