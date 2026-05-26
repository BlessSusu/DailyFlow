package com.dailyflow.ai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;

@Configuration
@ConditionalOnProperty(name = "dailyflow.ai.enabled", havingValue = "true")
public class SpringAiConfiguration {

    @Bean
    public OpenAiApi dailyflowOpenAiApi(
            @Value("${spring.ai.openai.api-key}") String apiKey,
            @Value("${spring.ai.openai.base-url}") String baseUrl,
            @Value("${spring.ai.openai.chat.completions-path:/v1/chat/completions}") String completionsPath) {
        if (!StringUtils.hasText(apiKey)) {
            throw new IllegalStateException("spring.ai.openai.api-key is required when dailyflow.ai.enabled=true");
        }
        MultiValueMap<String, String> headers = new LinkedMultiValueMap<>();
        headers.add("api-key", apiKey);
        return OpenAiApi.builder()
                .apiKey(apiKey)
                .baseUrl(baseUrl)
                .completionsPath(completionsPath)
                .headers(headers)
                .build();
    }

    @Bean
    public OpenAiChatModel dailyflowOpenAiChatModel(
            OpenAiApi dailyflowOpenAiApi,
            @Value("${spring.ai.openai.chat.options.model:mimo-v2.5-pro}") String model,
            @Value("${spring.ai.openai.chat.options.temperature:0.7}") Double temperature) {
        OpenAiChatOptions options = OpenAiChatOptions.builder()
                .model(model)
                .temperature(temperature)
                .build();
        return OpenAiChatModel.builder()
                .openAiApi(dailyflowOpenAiApi)
                .defaultOptions(options)
                .build();
    }

    @Bean
    public ChatClient dailyflowChatClient(OpenAiChatModel dailyflowOpenAiChatModel) {
        return ChatClient.builder(dailyflowOpenAiChatModel).build();
    }
}
