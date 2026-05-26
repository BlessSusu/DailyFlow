package com.dailyflow.boot.audio;

import com.dailyflow.api.dto.TranscriptionResponse;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;

@Service
public class AudioTranscriptionService {

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final String apiKey;
    private final String baseUrl;
    private final boolean enabled;

    public AudioTranscriptionService(
            ObjectMapper objectMapper,
            @Value("${spring.ai.openai.api-key:}") String apiKey,
            @Value("${spring.ai.openai.base-url:https://api.xiaomimimo.com}") String baseUrl,
            @Value("${dailyflow.ai.enabled:false}") boolean enabled) {
        this.objectMapper = objectMapper;
        this.apiKey = apiKey;
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        this.enabled = enabled;
        this.restClient = RestClient.create();
    }

    public TranscriptionResponse transcribe(MultipartFile file) {
        if (!enabled || !StringUtils.hasText(apiKey)) {
            throw new IllegalStateException("语音转写不可用：请配置 MIMO_API_KEY");
        }
        try {
            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("file", file.getResource());
            body.add("model", "whisper-1");

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);
            headers.setBearerAuth(apiKey);
            headers.add("api-key", apiKey);

            ResponseEntity<String> response = restClient.post()
                    .uri(baseUrl + "/v1/audio/transcriptions")
                    .headers(h -> {
                        h.addAll(headers);
                    })
                    .body(new HttpEntity<>(body, headers))
                    .retrieve()
                    .toEntity(String.class);

            JsonNode root = objectMapper.readTree(response.getBody());
            String text = root.path("text").asText("");
            if (!StringUtils.hasText(text)) {
                throw new IllegalStateException("转写结果为空");
            }
            return new TranscriptionResponse(text.trim());
        } catch (Exception e) {
            throw new IllegalStateException("语音转写失败: " + e.getMessage(), e);
        }
    }
}
