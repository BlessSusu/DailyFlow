package com.dailyflow.core.domain;

public record RoleInfo(
        RoleType code,
        String label,
        String defaultTemplateId
) {}
