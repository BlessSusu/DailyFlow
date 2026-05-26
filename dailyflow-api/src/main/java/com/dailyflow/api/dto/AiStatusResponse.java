package com.dailyflow.api.dto;

public record AiStatusResponse(
        boolean enabled,
        boolean available,
        String provider,
        String message
) {}
