package com.dailyflow.ai;

import com.dailyflow.core.domain.GenerationRequest;
import com.dailyflow.core.domain.GenerationResult;

public interface PolishLlmAdapter {

    boolean isAvailable();

    GenerationResult polish(GenerationRequest request, String ruleSkeleton);
}
