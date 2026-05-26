package com.dailyflow.boot.web;

import com.dailyflow.api.dto.FeishuCredentialRequest;
import com.dailyflow.api.dto.FeishuMessageRequest;
import com.dailyflow.boot.integration.feishu.FeishuService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/integrations/feishu")
public class FeishuController {

    private final FeishuService feishuService;

    public FeishuController(FeishuService feishuService) {
        this.feishuService = feishuService;
    }

    @GetMapping("/authorize-url")
    public Map<String, String> authorizeUrl(HttpServletRequest request) {
        return Map.of("url", feishuService.authorizeUrl(SessionIds.from(request)));
    }

    @GetMapping("/callback")
    public Map<String, String> callback(
            HttpServletRequest request, @RequestParam String code, @RequestParam(required = false) String state) {
        String sessionId = state != null ? state : SessionIds.from(request);
        feishuService.exchangeCode(sessionId, code);
        return Map.of("status", "ok");
    }

    @PostMapping("/credentials")
    public void credentials(HttpServletRequest request, @Valid @RequestBody FeishuCredentialRequest body) {
        feishuService.saveBotToken(SessionIds.from(request), body);
    }

    @PostMapping("/messages")
    public void send(HttpServletRequest request, @Valid @RequestBody FeishuMessageRequest body) {
        feishuService.sendMessage(SessionIds.from(request), body);
    }
}
