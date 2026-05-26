package com.dailyflow.api.dto;

import jakarta.validation.constraints.NotBlank;

public record GitCredentialRequest(
        @NotBlank String provider,
        @NotBlank String token,
        String username,
        String baseUrl
) {}
