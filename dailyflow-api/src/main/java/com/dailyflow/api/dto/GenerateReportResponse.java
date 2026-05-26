package com.dailyflow.api.dto;

import com.dailyflow.core.domain.EngineType;

public record GenerateReportResponse(
        String markdown,
        String plainText,
        EngineType engineUsed,
        long durationMs,
        String historyId,
        boolean fallbackFromLlm
) {
    public GenerateReportResponse(String markdown, String plainText, EngineType engineUsed, long durationMs) {
        this(markdown, plainText, engineUsed, durationMs, null, false);
    }
}
