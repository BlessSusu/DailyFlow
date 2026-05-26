package com.dailyflow.api.dto;

import jakarta.validation.constraints.NotBlank;

public record FeishuCredentialRequest(
        @NotBlank String tenantAccessToken,
        String receiveId
) {}
