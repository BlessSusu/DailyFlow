package com.dailyflow.ai;

import com.dailyflow.core.domain.GenerationRequest;
import com.dailyflow.core.domain.GenerationResult;

public class NoOpPolishLlmAdapter implements PolishLlmAdapter {

    @Override
    public boolean isAvailable() {
        return false;
    }

    @Override
    public GenerationResult polish(GenerationRequest request, String ruleSkeleton) {
        throw new UnsupportedOperationException("LLM is not enabled");
    }
}
