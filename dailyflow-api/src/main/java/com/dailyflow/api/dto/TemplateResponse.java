package com.dailyflow.api.dto;

import com.dailyflow.core.domain.ReportType;
import com.dailyflow.core.domain.RoleType;

import java.util.List;

public record TemplateResponse(
        String id,
        RoleType role,
        ReportType reportType,
        String title,
        List<String> quickPhrases
) {}
