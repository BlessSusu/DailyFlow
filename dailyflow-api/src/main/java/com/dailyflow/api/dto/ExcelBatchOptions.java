package com.dailyflow.api.dto;

import com.dailyflow.core.domain.EngineType;
import com.dailyflow.core.domain.ReportType;
import com.dailyflow.core.domain.RoleType;
import com.dailyflow.core.domain.StyleType;
import com.dailyflow.core.domain.ToneType;

public record ExcelBatchOptions(
        RoleType defaultRole,
        ReportType defaultReportType,
        ToneType defaultTone,
        StyleType defaultStyle,
        Integer defaultBusyLevel,
        EngineType defaultEngine
) {
    public ExcelBatchOptions {
        if (defaultRole == null) {
            defaultRole = RoleType.RD;
        }
        if (defaultReportType == null) {
            defaultReportType = ReportType.DAILY;
        }
        if (defaultTone == null) {
            defaultTone = ToneType.OBJECTIVE;
        }
        if (defaultStyle == null) {
            defaultStyle = StyleType.NEUTRAL;
        }
        if (defaultBusyLevel == null) {
            defaultBusyLevel = 70;
        }
        if (defaultEngine == null) {
            defaultEngine = EngineType.RULE;
        }
    }
}
