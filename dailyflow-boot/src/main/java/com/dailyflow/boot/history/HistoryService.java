package com.dailyflow.boot.history;

import com.dailyflow.api.dto.GenerateReportRequest;
import com.dailyflow.api.dto.HistoryItemResponse;
import com.dailyflow.core.domain.EngineType;
import com.dailyflow.core.domain.GenerationResult;
import com.dailyflow.core.domain.ReportType;
import com.dailyflow.core.domain.RoleType;
import com.dailyflow.core.domain.StyleType;
import com.dailyflow.core.domain.ToneType;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class HistoryService {

    private final GenerationHistoryRepository repository;
    private final ObjectMapper objectMapper;

    public HistoryService(GenerationHistoryRepository repository, ObjectMapper objectMapper) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    public String save(String sessionId, GenerateReportRequest request, GenerationResult result) {
        if (!StringUtils.hasText(sessionId) || "anonymous".equals(sessionId)) {
            return null;
        }
        GenerationHistoryEntity entity = new GenerationHistoryEntity();
        entity.setId(UUID.randomUUID().toString());
        entity.setSessionId(sessionId);
        entity.setRole(request.role().name());
        entity.setReportType(request.reportType().name());
        entity.setKeywordsJson(toJson(request.keywords()));
        entity.setTone(request.tone() != null ? request.tone().name() : ToneType.OBJECTIVE.name());
        entity.setStyle(request.style() != null ? request.style().name() : StyleType.NEUTRAL.name());
        entity.setBusyLevel(request.busyLevel() != null ? request.busyLevel() : 70);
        entity.setEngine(request.engine() != null ? request.engine().name() : EngineType.RULE.name());
        entity.setEngineUsed(result.engineUsed().name());
        entity.setMarkdown(result.markdown());
        entity.setPlainText(result.plainText());
        entity.setCreatedAt(Instant.now());
        repository.save(entity);
        return entity.getId();
    }

    public List<HistoryItemResponse> list(String sessionId, int limit) {
        return repository.findBySessionIdOrderByCreatedAtDesc(sessionId, PageRequest.of(0, limit))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public HistoryItemResponse get(String sessionId, String id) {
        return repository.findByIdAndSessionId(id, sessionId)
                .map(this::toResponse)
                .orElseThrow(() -> new IllegalArgumentException("历史记录不存在"));
    }

    private HistoryItemResponse toResponse(GenerationHistoryEntity entity) {
        return new HistoryItemResponse(
                entity.getId(),
                RoleType.valueOf(entity.getRole()),
                ReportType.valueOf(entity.getReportType()),
                fromJson(entity.getKeywordsJson()),
                ToneType.valueOf(entity.getTone()),
                StyleType.valueOf(entity.getStyle()),
                entity.getBusyLevel(),
                EngineType.valueOf(entity.getEngine()),
                EngineType.valueOf(entity.getEngineUsed()),
                entity.getMarkdown(),
                entity.getCreatedAt().toString());
    }

    private String toJson(List<String> keywords) {
        try {
            return objectMapper.writeValueAsString(keywords);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(e);
        }
    }

    private List<String> fromJson(String json) {
        try {
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (JsonProcessingException e) {
            return List.of();
        }
    }
}
