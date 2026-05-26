package com.dailyflow.core.domain;

import java.util.List;

public record TemplateInfo(
        String id,
        RoleType role,
        ReportType reportType,
        String title,
        List<String> quickPhrases
) {}
