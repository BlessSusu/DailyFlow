package com.dailyflow.boot.web;

import com.dailyflow.api.dto.AiStatusResponse;
import com.dailyflow.boot.service.AiStatusService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/ai")
public class AiStatusController {

    private final AiStatusService aiStatusService;

    public AiStatusController(AiStatusService aiStatusService) {
        this.aiStatusService = aiStatusService;
    }

    @GetMapping("/status")
    public AiStatusResponse status() {
        return aiStatusService.getStatus();
    }
}
