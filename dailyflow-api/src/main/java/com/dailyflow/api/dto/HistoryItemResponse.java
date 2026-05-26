package com.dailyflow.api.dto;

import com.dailyflow.core.domain.EngineType;
import com.dailyflow.core.domain.ReportType;
import com.dailyflow.core.domain.RoleType;
import com.dailyflow.core.domain.StyleType;
import com.dailyflow.core.domain.ToneType;

import java.util.List;

public record HistoryItemResponse(
        String id,
        RoleType role,
        ReportType reportType,
        List<String> keywords,
        ToneType tone,
        StyleType style,
        int busyLevel,
        EngineType engine,
        EngineType engineUsed,
        String markdown,
        String createdAt
) {}
