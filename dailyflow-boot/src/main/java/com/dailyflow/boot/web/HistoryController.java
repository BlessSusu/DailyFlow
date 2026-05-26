package com.dailyflow.boot.web;

import com.dailyflow.api.dto.HistoryItemResponse;
import com.dailyflow.boot.history.HistoryService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/history")
public class HistoryController {

    private final HistoryService historyService;

    public HistoryController(HistoryService historyService) {
        this.historyService = historyService;
    }

    @GetMapping
    public List<HistoryItemResponse> list(
            HttpServletRequest request,
            @RequestParam(defaultValue = "20") int limit) {
        return historyService.list(SessionIds.from(request), limit);
    }

    @GetMapping("/{id}")
    public HistoryItemResponse get(@PathVariable String id, HttpServletRequest request) {
        return historyService.get(SessionIds.from(request), id);
    }
}
