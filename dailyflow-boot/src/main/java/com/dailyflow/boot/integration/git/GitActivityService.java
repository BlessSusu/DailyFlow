package com.dailyflow.boot.integration.git;

import com.dailyflow.api.dto.GitActivityItem;
import com.dailyflow.api.dto.GitCredentialRequest;
import com.dailyflow.api.dto.GitDraftRequest;
import com.dailyflow.api.dto.GitDraftResponse;
import com.dailyflow.api.dto.GenerateReportRequest;
import com.dailyflow.api.dto.GenerateReportResponse;
import com.dailyflow.boot.integration.CredentialStore;
import com.dailyflow.boot.service.ReportGenerationService;
import com.dailyflow.core.domain.EngineType;
import com.dailyflow.core.domain.ReportType;
import com.dailyflow.core.domain.RoleType;
import com.dailyflow.core.domain.StyleType;
import com.dailyflow.core.domain.ToneType;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class GitActivityService {

    private final CredentialStore credentialStore;
    private final ReportGenerationService reportGenerationService;
    private final RestClient restClient = RestClient.create();

    public GitActivityService(CredentialStore credentialStore, ReportGenerationService reportGenerationService) {
        this.credentialStore = credentialStore;
        this.reportGenerationService = reportGenerationService;
    }

    public void saveCredentials(String sessionId, GitCredentialRequest request) {
        credentialStore.save(sessionId, request.provider(), Map.of(
                "token", request.token(),
                "username", request.username() != null ? request.username() : ""));
    }

    public List<GitActivityItem> listTodayActivities(String sessionId, String provider) {
        Map<String, String> creds = credentialStore.get(sessionId, provider)
                .orElseThrow(() -> new IllegalArgumentException("请先配置 Git Token"));
        String token = creds.get("token");
        if ("gitlab".equalsIgnoreCase(provider)) {
            return fetchGitLabEvents(token, creds.getOrDefault("baseUrl", "https://gitlab.com"));
        }
        return fetchGitHubEvents(token);
    }

    public GitDraftResponse generateDraft(String sessionId, GitDraftRequest request) {
        List<String> keywords = request.selectedActivities().stream()
                .map(GitActivityItem::title)
                .limit(10)
                .toList();
        GenerateReportRequest gen = new GenerateReportRequest(
                request.role() != null ? request.role() : RoleType.RD,
                request.reportType() != null ? request.reportType() : ReportType.DAILY,
                keywords,
                request.tone() != null ? request.tone() : ToneType.OBJECTIVE,
                request.style() != null ? request.style() : StyleType.NEUTRAL,
                request.busyLevel() != null ? request.busyLevel() : 70,
                request.engine() != null ? request.engine() : EngineType.RULE);
        GenerateReportResponse response = reportGenerationService.generate(gen, false, sessionId);
        return new GitDraftResponse(response.markdown(), response.engineUsed(), response.historyId());
    }

    private List<GitActivityItem> fetchGitHubEvents(String token) {
        String today = LocalDate.now().format(DateTimeFormatter.ISO_DATE);
        JsonNode events = restClient.get()
                .uri("https://api.github.com/users/repos")
                .header("Authorization", "Bearer " + token)
                .header("Accept", "application/vnd.github+json")
                .retrieve()
                .body(JsonNode.class);
        List<GitActivityItem> items = new ArrayList<>();
        JsonNode userEvents = restClient.get()
                .uri("https://api.github.com/user/events?per_page=30")
                .header("Authorization", "Bearer " + token)
                .header("Accept", "application/vnd.github+json")
                .retrieve()
                .body(JsonNode.class);
        if (userEvents != null && userEvents.isArray()) {
            for (JsonNode event : userEvents) {
                String created = event.path("created_at").asText("");
                if (!created.startsWith(today)) {
                    continue;
                }
                String type = event.path("type").asText("Event");
                String title = extractGitHubTitle(event, type);
                items.add(new GitActivityItem(event.path("id").asText(), type, title, created));
            }
        }
        if (items.isEmpty() && events != null) {
            items.add(new GitActivityItem("none", "Info", "今日暂无 GitHub 公开活动", today));
        }
        return items;
    }

    private String extractGitHubTitle(JsonNode event, String type) {
        JsonNode payload = event.path("payload");
        return switch (type) {
            case "PushEvent" -> {
                JsonNode commits = payload.path("commits");
                if (commits.isArray() && !commits.isEmpty()) {
                    yield commits.get(0).path("message").asText("Push");
                }
                yield "Push";
            }
            case "PullRequestEvent" -> payload.path("pull_request").path("title").asText("Pull Request");
            case "IssuesEvent" -> payload.path("issue").path("title").asText("Issue");
            default -> type;
        };
    }

    private List<GitActivityItem> fetchGitLabEvents(String token, String baseUrl) {
        String today = LocalDate.now().format(DateTimeFormatter.ISO_DATE);
        JsonNode events = restClient.get()
                .uri(baseUrl + "/api/v4/events?per_page=30")
                .header("PRIVATE-TOKEN", token)
                .retrieve()
                .body(JsonNode.class);
        List<GitActivityItem> items = new ArrayList<>();
        if (events != null && events.isArray()) {
            for (JsonNode event : events) {
                String created = event.path("created_at").asText("");
                if (!created.startsWith(today)) {
                    continue;
                }
                String title = event.path("push_data").path("commit_title").asText(
                        event.path("target_title").asText(event.path("action_name").asText("Activity")));
                items.add(new GitActivityItem(
                        String.valueOf(event.path("id").asLong()),
                        event.path("action_name").asText("event"),
                        title,
                        created));
            }
        }
        if (items.isEmpty()) {
            items.add(new GitActivityItem("none", "Info", "今日暂无 GitLab 活动", today));
        }
        return items;
    }
}
