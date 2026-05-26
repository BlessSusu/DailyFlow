package com.dailyflow.ai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

import java.time.Duration;

@Configuration
@Import(SpringAiConfiguration.class)
public class AiConfiguration {

    @Bean
    public PolishLlmAdapter polishLlmAdapter(
            ObjectProvider<ChatClient> chatClientProvider,
            @Value("${dailyflow.ai.enabled:false}") boolean aiEnabled,
            @Value("${dailyflow.ai.provider:mimo}") String provider,
            @Value("${dailyflow.ai.cache-enabled:true}") boolean cacheEnabled) {
        PolishLlmAdapter adapter;
        if (aiEnabled) {
            ChatClient chatClient = chatClientProvider.getIfAvailable();
            if (chatClient != null) {
                adapter = new ChatClientPolishLlmAdapter(chatClient, provider);
            } else {
                adapter = new NoOpPolishLlmAdapter();
            }
        } else {
            adapter = new NoOpPolishLlmAdapter();
        }
        if (cacheEnabled && adapter.isAvailable()) {
            return new CachingPolishLlmAdapter(adapter, Duration.ofHours(24));
        }
        return adapter;
    }
}
