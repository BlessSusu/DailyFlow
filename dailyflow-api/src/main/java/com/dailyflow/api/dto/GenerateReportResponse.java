package com.dailyflow.api.dto;

import com.dailyflow.core.domain.EngineType;

public record GenerateReportResponse(
        String markdown,
        String plainText,
        EngineType engineUsed,
        long durationMs
) {}
