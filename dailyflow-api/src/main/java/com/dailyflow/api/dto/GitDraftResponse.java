package com.dailyflow.api.dto;

import com.dailyflow.core.domain.EngineType;

public record GitDraftResponse(String markdown, EngineType engineUsed, String historyId) {}
