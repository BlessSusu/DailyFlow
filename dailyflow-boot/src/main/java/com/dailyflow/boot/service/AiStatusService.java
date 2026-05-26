package com.dailyflow.boot.service;

import com.dailyflow.ai.PolishLlmAdapter;
import com.dailyflow.api.dto.AiStatusResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class AiStatusService {

    private final boolean enabled;
    private final String provider;
    private final ObjectProvider<ChatClient> chatClientProvider;
    private final PolishLlmAdapter polishLlmAdapter;

    public AiStatusService(
            @Value("${dailyflow.ai.enabled:false}") boolean enabled,
            @Value("${dailyflow.ai.provider:mimo}") String provider,
            ObjectProvider<ChatClient> chatClientProvider,
            PolishLlmAdapter polishLlmAdapter) {
        this.enabled = enabled;
        this.provider = provider;
        this.chatClientProvider = chatClientProvider;
        this.polishLlmAdapter = polishLlmAdapter;
    }

    public AiStatusResponse getStatus() {
        if (!enabled) {
            return new AiStatusResponse(false, false, provider, "AI 未启用（dailyflow.ai.enabled=false）");
        }
        String apiKey = System.getenv("MIMO_API_KEY");
        if (!StringUtils.hasText(apiKey)) {
            apiKey = System.getProperty("MIMO_API_KEY");
        }
        boolean hasClient = chatClientProvider.getIfAvailable() != null && polishLlmAdapter.isAvailable();
        if (!hasClient) {
            return new AiStatusResponse(true, false, provider,
                    "LLM 不可用：请配置 MIMO_API_KEY 或 application-local.yml");
        }
        return new AiStatusResponse(true, true, provider, "LLM 就绪");
    }
}
