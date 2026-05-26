package com.dailyflow.boot.web;

import com.dailyflow.api.dto.AnalyticsEventRequest;
import com.dailyflow.boot.analytics.AnalyticsService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @PostMapping("/events")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void track(@Valid @RequestBody AnalyticsEventRequest request) {
        analyticsService.track(request);
    }

    @GetMapping("/events")
    public List<Map<String, Object>> recent(
            @RequestParam String event,
            @RequestParam(defaultValue = "50") int limit) {
        return analyticsService.recentByEvent(event, limit);
    }
}
