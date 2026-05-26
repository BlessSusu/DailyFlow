package com.dailyflow.api.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.Map;

public record AnalyticsEventRequest(
        @NotBlank String event,
        String sessionId,
        Map<String, Object> payload
) {}
