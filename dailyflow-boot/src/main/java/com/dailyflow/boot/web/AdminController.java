package com.dailyflow.boot.web;

import com.dailyflow.boot.admin.TemplateReloadService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminController {

    private final TemplateReloadService templateReloadService;
    private final String adminToken;

    public AdminController(
            TemplateReloadService templateReloadService,
            @Value("${dailyflow.admin.token:}") String adminToken) {
        this.templateReloadService = templateReloadService;
        this.adminToken = adminToken;
    }

    @PostMapping("/reload")
    public Map<String, String> reload(@RequestHeader(value = "X-Admin-Token", required = false) String token) {
        if (StringUtils.hasText(adminToken) && !adminToken.equals(token)) {
            throw new IllegalArgumentException("无效的管理 Token");
        }
        templateReloadService.reload();
        return Map.of("status", "reloaded");
    }
}
