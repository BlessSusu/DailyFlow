package com.dailyflow.api.dto;

import com.dailyflow.core.domain.EngineType;
import com.dailyflow.core.domain.ReportType;
import com.dailyflow.core.domain.RoleType;
import com.dailyflow.core.domain.StyleType;
import com.dailyflow.core.domain.ToneType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record GenerateReportRequest(
        @NotNull RoleType role,
        @NotNull ReportType reportType,
        @NotEmpty List<String> keywords,
        ToneType tone,
        StyleType style,
        @Min(0) @Max(100) Integer busyLevel,
        EngineType engine
) {}
