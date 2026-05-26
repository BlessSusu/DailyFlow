package com.dailyflow.ai;

import com.dailyflow.core.domain.EngineType;
import com.dailyflow.core.domain.GenerationRequest;
import com.dailyflow.core.domain.GenerationResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;

public class ChatClientPolishLlmAdapter implements PolishLlmAdapter {

    private static final Logger log = LoggerFactory.getLogger(ChatClientPolishLlmAdapter.class);

    private final ChatClient chatClient;
    private final String provider;

    public ChatClientPolishLlmAdapter(ChatClient chatClient, String provider) {
        this.chatClient = chatClient;
        this.provider = provider;
    }

    @Override
    public boolean isAvailable() {
        return true;
    }

    @Override
    public GenerationResult polish(GenerationRequest request, String ruleSkeleton) {
        long start = System.currentTimeMillis();
        log.info("LLM polish via Spring AI, provider={}", provider);

        String systemPrompt = """
                你是 DailyFlow 工作汇报润色助手。仅根据用户提供的关键词和骨架扩写，禁止虚构会议、数据或成果。
                输出 Markdown 格式，保持原有章节结构。语气：%s，风格：%s。
                """.formatted(request.tone().getLabel(), request.style().getLabel());

        String userPrompt = """
                角色：%s
                汇报类型：%s
                关键词：%s
                忙碌指数：%d
                规则引擎骨架：
                %s
                请在不改变事实的前提下润色上述骨架。
                """.formatted(
                request.role().getLabel(),
                request.reportType().getLabel(),
                String.join("、", request.keywords()),
                request.busyLevel(),
                ruleSkeleton);

        try {
            String markdown = chatClient.prompt()
                    .system(systemPrompt)
                    .user(userPrompt)
                    .call()
                    .content();
            if (markdown == null || markdown.isBlank()) {
                throw new IllegalStateException("LLM returned empty content");
            }
            long duration = System.currentTimeMillis() - start;
            log.info("LLM polish succeeded in {}ms", duration);
            return new GenerationResult(markdown.trim(), stripMarkdown(markdown), EngineType.LLM, duration);
        } catch (Exception e) {
            log.error("LLM polish failed (provider={}): {}", provider, e.getMessage(), e);
            throw e;
        }
    }

    private String stripMarkdown(String markdown) {
        return markdown
                .replaceAll("(?m)^#+\\s*", "")
                .replaceAll("\\*\\*", "")
                .trim();
    }
}
