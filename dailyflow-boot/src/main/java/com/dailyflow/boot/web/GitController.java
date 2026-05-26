package com.dailyflow.boot.web;

import com.dailyflow.api.dto.GitActivityItem;
import com.dailyflow.api.dto.GitCredentialRequest;
import com.dailyflow.api.dto.GitDraftRequest;
import com.dailyflow.api.dto.GitDraftResponse;
import com.dailyflow.boot.integration.git.GitActivityService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/integrations/git")
public class GitController {

    private final GitActivityService gitActivityService;

    public GitController(GitActivityService gitActivityService) {
        this.gitActivityService = gitActivityService;
    }

    @PostMapping("/credentials")
    public void saveCredentials(
            HttpServletRequest request, @Valid @RequestBody GitCredentialRequest body) {
        gitActivityService.saveCredentials(SessionIds.from(request), body);
    }

    @GetMapping("/activities")
    public List<GitActivityItem> activities(
            HttpServletRequest request, @RequestParam(defaultValue = "github") String provider) {
        return gitActivityService.listTodayActivities(SessionIds.from(request), provider);
    }

    @PostMapping("/draft")
    public GitDraftResponse draft(HttpServletRequest request, @Valid @RequestBody GitDraftRequest body) {
        return gitActivityService.generateDraft(SessionIds.from(request), body);
    }
}
