package com.dailyflow.boot.analytics;

import com.dailyflow.api.dto.AnalyticsEventRequest;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class AnalyticsService {

    private final AnalyticsEventRepository repository;
    private final ObjectMapper objectMapper;

    public AnalyticsService(AnalyticsEventRepository repository, ObjectMapper objectMapper) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    public void track(AnalyticsEventRequest request) {
        AnalyticsEventEntity entity = new AnalyticsEventEntity();
        entity.setId(UUID.randomUUID().toString());
        entity.setEvent(request.event());
        entity.setSessionId(request.sessionId());
        if (request.payload() != null && !request.payload().isEmpty()) {
            try {
                entity.setPayloadJson(objectMapper.writeValueAsString(request.payload()));
            } catch (JsonProcessingException e) {
                entity.setPayloadJson("{}");
            }
        }
        entity.setCreatedAt(Instant.now());
        repository.save(entity);
    }

    public List<Map<String, Object>> recentByEvent(String event, int limit) {
        return repository.findByEventOrderByCreatedAtDesc(event, PageRequest.of(0, limit))
                .stream()
                .map(e -> Map.<String, Object>of(
                        "id", e.getId(),
                        "event", e.getEvent(),
                        "sessionId", e.getSessionId() != null ? e.getSessionId() : "",
                        "createdAt", e.getCreatedAt().toString()))
                .toList();
    }
}
