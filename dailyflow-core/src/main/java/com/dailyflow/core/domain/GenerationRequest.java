package com.dailyflow.core.domain;

import java.util.List;

public record GenerationRequest(
        RoleType role,
        ReportType reportType,
        List<String> keywords,
        ToneType tone,
        StyleType style,
        int busyLevel,
        EngineType engine,
        boolean regenerate
) {
    public GenerationRequest {
        if (keywords == null || keywords.isEmpty()) {
            throw new IllegalArgumentException("keywords must not be empty");
        }
        if (busyLevel < 0 || busyLevel > 100) {
            throw new IllegalArgumentException("busyLevel must be between 0 and 100");
        }
        if (engine == null) {
            engine = EngineType.RULE;
        }
        if (tone == null) {
            tone = ToneType.OBJECTIVE;
        }
        if (style == null) {
            style = StyleType.NEUTRAL;
        }
    }
}
