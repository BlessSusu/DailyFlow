package com.dailyflow.api.dto;

import com.dailyflow.core.domain.RoleType;

public record RoleResponse(
        RoleType code,
        String label,
        String defaultTemplateId
) {}
