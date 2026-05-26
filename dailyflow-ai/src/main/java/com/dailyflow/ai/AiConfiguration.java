package com.dailyflow.ai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import(SpringAiConfiguration.class)
public class AiConfiguration {

    @Bean
    public PolishLlmAdapter polishLlmAdapter(
            ObjectProvider<ChatClient> chatClientProvider,
            @Value("${dailyflow.ai.enabled:false}") boolean aiEnabled,
            @Value("${dailyflow.ai.provider:mimo}") String provider) {
        if (aiEnabled) {
            ChatClient chatClient = chatClientProvider.getIfAvailable();
            if (chatClient != null) {
                return new ChatClientPolishLlmAdapter(chatClient, provider);
            }
        }
        return new NoOpPolishLlmAdapter();
    }
}
