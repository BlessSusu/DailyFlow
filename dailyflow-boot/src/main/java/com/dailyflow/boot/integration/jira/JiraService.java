package com.dailyflow.boot.integration.jira;

import com.dailyflow.api.dto.JiraCredentialRequest;
import com.dailyflow.api.dto.JiraIssueItem;
import com.dailyflow.boot.integration.CredentialStore;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;

@Service
public class JiraService {

    private final CredentialStore credentialStore;
    private final RestClient restClient = RestClient.create();

    public JiraService(CredentialStore credentialStore) {
        this.credentialStore = credentialStore;
    }

    public void saveCredentials(String sessionId, JiraCredentialRequest request) {
        credentialStore.save(sessionId, "jira", Map.of(
                "email", request.email(),
                "token", request.apiToken(),
                "baseUrl", request.baseUrl().replaceAll("/$", "")));
    }

    public List<JiraIssueItem> listTodayIssues(String sessionId) {
        Map<String, String> creds = credentialStore.get(sessionId, "jira")
                .orElseThrow(() -> new IllegalArgumentException("请先配置 Jira"));
        String auth = Base64.getEncoder().encodeToString(
                (creds.get("email") + ":" + creds.get("token")).getBytes(StandardCharsets.UTF_8));
        String jql = "updated >= startOfDay() ORDER BY updated DESC";
        JsonNode response = restClient.get()
                .uri(creds.get("baseUrl") + "/rest/api/3/search?jql={jql}&maxResults=20", jql)
                .header("Authorization", "Basic " + auth)
                .header("Accept", "application/json")
                .retrieve()
                .body(JsonNode.class);
        List<JiraIssueItem> items = new ArrayList<>();
        if (response != null && response.path("issues").isArray()) {
            for (JsonNode issue : response.path("issues")) {
                items.add(new JiraIssueItem(
                        issue.path("key").asText(),
                        issue.path("fields").path("summary").asText(),
                        issue.path("fields").path("status").path("name").asText("")));
            }
        }
        if (items.isEmpty()) {
            items.add(new JiraIssueItem("—", "今日暂无 Jira 更新", ""));
        }
        return items;
    }

    public List<String> toKeywords(List<JiraIssueItem> issues) {
        return issues.stream()
                .map(i -> i.key() + " " + i.summary())
                .filter(StringUtils::hasText)
                .limit(10)
                .toList();
    }
}
