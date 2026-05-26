package com.dailyflow.api.dto;

import com.dailyflow.core.domain.EngineType;
import com.dailyflow.core.domain.ReportType;
import com.dailyflow.core.domain.RoleType;
import com.dailyflow.core.domain.StyleType;
import com.dailyflow.core.domain.ToneType;

import java.util.List;

public record GitDraftRequest(
        List<GitActivityItem> selectedActivities,
        RoleType role,
        ReportType reportType,
        ToneType tone,
        StyleType style,
        Integer busyLevel,
        EngineType engine
) {}
