package com.dailyflow.boot.web;

import com.dailyflow.api.dto.JiraCredentialRequest;
import com.dailyflow.api.dto.JiraIssueItem;
import com.dailyflow.boot.integration.jira.JiraService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/integrations/jira")
public class JiraController {

    private final JiraService jiraService;

    public JiraController(JiraService jiraService) {
        this.jiraService = jiraService;
    }

    @PostMapping("/credentials")
    public void credentials(HttpServletRequest request, @Valid @RequestBody JiraCredentialRequest body) {
        jiraService.saveCredentials(SessionIds.from(request), body);
    }

    @GetMapping("/issues/today")
    public List<JiraIssueItem> today(HttpServletRequest request) {
        return jiraService.listTodayIssues(SessionIds.from(request));
    }

    @GetMapping("/keywords")
    public List<String> keywords(HttpServletRequest request) {
        return jiraService.toKeywords(jiraService.listTodayIssues(SessionIds.from(request)));
    }
}
