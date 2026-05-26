package com.dailyflow.core.domain;

public record GenerationResult(
        String markdown,
        String plainText,
        EngineType engineUsed,
        long durationMs
) {}
