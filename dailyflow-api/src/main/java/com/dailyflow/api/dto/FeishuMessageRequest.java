package com.dailyflow.api.dto;

import jakarta.validation.constraints.NotBlank;

public record FeishuMessageRequest(@NotBlank String text, String receiveId) {}
