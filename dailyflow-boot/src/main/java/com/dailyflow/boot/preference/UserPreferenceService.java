package com.dailyflow.boot.preference;

import com.dailyflow.api.dto.GenerateReportRequest;
import com.dailyflow.api.dto.UserPreferenceResponse;
import com.dailyflow.api.dto.UserPreferenceUpdateRequest;
import com.dailyflow.core.domain.EngineType;
import com.dailyflow.core.domain.ReportType;
import com.dailyflow.core.domain.RoleType;
import com.dailyflow.core.domain.StyleType;
import com.dailyflow.core.domain.ToneType;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Instant;

@Service
public class UserPreferenceService {

    private final UserPreferenceRepository repository;

    public UserPreferenceService(UserPreferenceRepository repository) {
        this.repository = repository;
    }

    public GenerateReportRequest applyDefaults(String sessionId, GenerateReportRequest dto) {
        if (!StringUtils.hasText(sessionId) || "anonymous".equals(sessionId)) {
            return dto;
        }
        return repository.findById(sessionId)
                .map(pref -> merge(dto, pref))
                .orElse(dto);
    }

    public void saveFromRequest(String sessionId, GenerateReportRequest dto) {
        if (!StringUtils.hasText(sessionId) || "anonymous".equals(sessionId)) {
            return;
        }
        UserPreferenceEntity entity = repository.findById(sessionId).orElseGet(UserPreferenceEntity::new);
        entity.setSessionId(sessionId);
        if (dto.role() != null) {
            entity.setRole(dto.role().name());
        }
        if (dto.reportType() != null) {
            entity.setReportType(dto.reportType().name());
        }
        if (dto.tone() != null) {
            entity.setTone(dto.tone().name());
        }
        if (dto.style() != null) {
            entity.setStyle(dto.style().name());
        }
        if (dto.busyLevel() != null) {
            entity.setBusyLevel(dto.busyLevel());
        }
        if (dto.engine() != null) {
            entity.setEngine(dto.engine().name());
        }
        entity.setUpdatedAt(Instant.now());
        repository.save(entity);
    }

    public UserPreferenceResponse get(String sessionId) {
        return repository.findById(sessionId)
                .map(this::toResponse)
                .orElse(new UserPreferenceResponse(null, null, null, null, null, null, null));
    }

    public UserPreferenceResponse update(String sessionId, UserPreferenceUpdateRequest request) {
        UserPreferenceEntity entity = repository.findById(sessionId).orElseGet(UserPreferenceEntity::new);
        entity.setSessionId(sessionId);
        if (request.role() != null) {
            entity.setRole(request.role().name());
        }
        if (request.reportType() != null) {
            entity.setReportType(request.reportType().name());
        }
        if (request.tone() != null) {
            entity.setTone(request.tone().name());
        }
        if (request.style() != null) {
            entity.setStyle(request.style().name());
        }
        if (request.busyLevel() != null) {
            entity.setBusyLevel(request.busyLevel());
        }
        if (request.engine() != null) {
            entity.setEngine(request.engine().name());
        }
        if (request.modelProfile() != null) {
            entity.setModelProfile(request.modelProfile());
        }
        entity.setUpdatedAt(Instant.now());
        repository.save(entity);
        return toResponse(entity);
    }

    private GenerateReportRequest merge(GenerateReportRequest dto, UserPreferenceEntity pref) {
        return new GenerateReportRequest(
                dto.role() != null ? dto.role() : parseEnum(pref.getRole(), RoleType.class, RoleType.RD),
                dto.reportType() != null ? dto.reportType()
                        : parseEnum(pref.getReportType(), ReportType.class, ReportType.DAILY),
                dto.keywords(),
                dto.tone() != null ? dto.tone() : parseEnum(pref.getTone(), ToneType.class, ToneType.OBJECTIVE),
                dto.style() != null ? dto.style() : parseEnum(pref.getStyle(), StyleType.class, StyleType.NEUTRAL),
                dto.busyLevel() != null ? dto.busyLevel() : (pref.getBusyLevel() != null ? pref.getBusyLevel() : 70),
                dto.engine() != null ? dto.engine() : parseEnum(pref.getEngine(), EngineType.class, EngineType.RULE));
    }

    private UserPreferenceResponse toResponse(UserPreferenceEntity entity) {
        return new UserPreferenceResponse(
                parseEnum(entity.getRole(), RoleType.class, null),
                parseEnum(entity.getReportType(), ReportType.class, null),
                parseEnum(entity.getTone(), ToneType.class, null),
                parseEnum(entity.getStyle(), StyleType.class, null),
                entity.getBusyLevel(),
                parseEnum(entity.getEngine(), EngineType.class, null),
                entity.getModelProfile());
    }

    private <E extends Enum<E>> E parseEnum(String value, Class<E> type, E defaultValue) {
        if (!StringUtils.hasText(value)) {
            return defaultValue;
        }
        try {
            return Enum.valueOf(type, value);
        } catch (IllegalArgumentException e) {
            return defaultValue;
        }
    }
}
