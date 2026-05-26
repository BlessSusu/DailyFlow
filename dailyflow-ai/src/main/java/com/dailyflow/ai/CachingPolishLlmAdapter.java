package com.dailyflow.ai;

import com.dailyflow.core.domain.GenerationRequest;
import com.dailyflow.core.domain.GenerationResult;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.HexFormat;

public class CachingPolishLlmAdapter implements PolishLlmAdapter {

    private final PolishLlmAdapter delegate;
    private final Cache<String, GenerationResult> cache;

    public CachingPolishLlmAdapter(PolishLlmAdapter delegate, Duration ttl) {
        this.delegate = delegate;
        this.cache = Caffeine.newBuilder().expireAfterWrite(ttl).maximumSize(500).build();
    }

    @Override
    public boolean isAvailable() {
        return delegate.isAvailable();
    }

    @Override
    public GenerationResult polish(GenerationRequest request, String ruleMarkdown) {
        String key = hash(request, ruleMarkdown);
        GenerationResult cached = cache.getIfPresent(key);
        if (cached != null) {
            return cached;
        }
        GenerationResult result = delegate.polish(request, ruleMarkdown);
        cache.put(key, result);
        return result;
    }

    private String hash(GenerationRequest request, String ruleMarkdown) {
        try {
            String raw = request.role() + "|" + request.reportType() + "|" + request.keywords()
                    + "|" + request.tone() + "|" + ruleMarkdown;
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(raw.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);
        } catch (Exception e) {
            return ruleMarkdown;
        }
    }
}
