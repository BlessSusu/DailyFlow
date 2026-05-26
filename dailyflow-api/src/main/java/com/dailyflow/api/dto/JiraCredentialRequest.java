package com.dailyflow.api.dto;

import jakarta.validation.constraints.NotBlank;

public record JiraCredentialRequest(
        @NotBlank String baseUrl,
        @NotBlank String email,
        @NotBlank String apiToken
) {}
