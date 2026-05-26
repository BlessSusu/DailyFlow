package com.dailyflow.boot.integration.feishu;

import com.dailyflow.api.dto.FeishuCredentialRequest;
import com.dailyflow.api.dto.FeishuMessageRequest;
import com.dailyflow.boot.integration.CredentialStore;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Service
public class FeishuService {

    private final CredentialStore credentialStore;
    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final String appId;
    private final String appSecret;
    private final String redirectUri;

    public FeishuService(
            CredentialStore credentialStore,
            ObjectMapper objectMapper,
            @Value("${dailyflow.feishu.app-id:}") String appId,
            @Value("${dailyflow.feishu.app-secret:}") String appSecret,
            @Value("${dailyflow.feishu.redirect-uri:http://localhost:3000/feishu/callback}") String redirectUri) {
        this.credentialStore = credentialStore;
        this.objectMapper = objectMapper;
        this.appId = appId;
        this.appSecret = appSecret;
        this.redirectUri = redirectUri;
        this.restClient = RestClient.create();
    }

    public String authorizeUrl(String sessionId) {
        if (!StringUtils.hasText(appId)) {
            throw new IllegalStateException("未配置 dailyflow.feishu.app-id");
        }
        return "https://open.feishu.cn/open-apis/authen/v1/authorize"
                + "?app_id=" + appId
                + "&redirect_uri=" + redirectUri
                + "&state=" + sessionId;
    }

    public void saveBotToken(String sessionId, FeishuCredentialRequest request) {
        credentialStore.save(sessionId, "feishu", Map.of(
                "tenant_access_token", request.tenantAccessToken(),
                "receive_id", request.receiveId() != null ? request.receiveId() : ""));
    }

    public void sendMessage(String sessionId, FeishuMessageRequest request) {
        Map<String, String> creds = credentialStore.get(sessionId, "feishu")
                .orElseThrow(() -> new IllegalArgumentException("请先配置飞书 Bot Token"));
        String token = creds.get("tenant_access_token");
        String receiveId = StringUtils.hasText(request.receiveId())
                ? request.receiveId()
                : creds.getOrDefault("receive_id", "");
        try {
            String body = objectMapper.writeValueAsString(Map.of(
                    "receive_id", receiveId,
                    "msg_type", "text",
                    "content", Map.of("text", request.text())));
            restClient.post()
                    .uri("https://open.feishu.cn/open-apis/im/v1/messages?receive_id_type=open_id")
                    .header("Authorization", "Bearer " + token)
                    .header("Content-Type", "application/json")
                    .body(body)
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception e) {
            JsonNode ignored = restClient.post()
                    .uri("https://open.feishu.cn/open-apis/im/v1/messages?receive_id_type=chat_id")
                    .header("Authorization", "Bearer " + token)
                    .header("Content-Type", "application/json")
                    .body("{\"receive_id\":\"" + receiveId + "\",\"msg_type\":\"text\",\"content\":{\"text\":\""
                            + request.text().replace("\"", "\\\"") + "\"}}")
                    .retrieve()
                    .body(JsonNode.class);
            if (ignored == null) {
                throw new IllegalStateException("飞书消息发送失败: " + e.getMessage(), e);
            }
        }
    }

    public void exchangeCode(String sessionId, String code) {
        if (!StringUtils.hasText(appId) || !StringUtils.hasText(appSecret)) {
            throw new IllegalStateException("飞书 OAuth 未配置");
        }
        JsonNode tokenResponse = restClient.post()
                .uri("https://open.feishu.cn/open-apis/authen/v1/oidc/access_token")
                .header("Content-Type", "application/json")
                .body(Map.of(
                        "grant_type", "authorization_code",
                        "code", code,
                        "app_id", appId,
                        "app_secret", appSecret))
                .retrieve()
                .body(JsonNode.class);
        String accessToken = tokenResponse != null
                ? tokenResponse.path("data").path("access_token").asText("")
                : "";
        if (!StringUtils.hasText(accessToken)) {
            throw new IllegalStateException("飞书 OAuth 换取 Token 失败");
        }
        credentialStore.save(sessionId, "feishu", Map.of("tenant_access_token", accessToken, "receive_id", ""));
    }
}
