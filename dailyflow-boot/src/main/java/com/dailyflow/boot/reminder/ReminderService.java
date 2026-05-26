package com.dailyflow.boot.reminder;

import com.dailyflow.api.dto.ReminderSubscriptionRequest;
import com.dailyflow.api.dto.ReminderSubscriptionResponse;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class ReminderService {

    private final ReminderSubscriptionRepository repository;

    public ReminderService(ReminderSubscriptionRepository repository) {
        this.repository = repository;
    }

    public ReminderSubscriptionResponse subscribe(String sessionId, ReminderSubscriptionRequest request) {
        ReminderSubscriptionEntity entity = repository.findById(sessionId).orElseGet(ReminderSubscriptionEntity::new);
        entity.setSessionId(sessionId);
        entity.setEmail(request.email());
        entity.setEnabled(request.enabled() == null || request.enabled());
        if (request.remindHour() != null) {
            entity.setRemindHour(request.remindHour());
        }
        if (request.remindMinute() != null) {
            entity.setRemindMinute(request.remindMinute());
        }
        entity.setUpdatedAt(Instant.now());
        repository.save(entity);
        return toResponse(entity);
    }

    public ReminderSubscriptionResponse get(String sessionId) {
        return repository.findById(sessionId).map(this::toResponse).orElse(null);
    }

    public List<ReminderSubscriptionEntity> activeSubscriptions() {
        return repository.findByEnabledTrue();
    }

    private ReminderSubscriptionResponse toResponse(ReminderSubscriptionEntity entity) {
        return new ReminderSubscriptionResponse(
                entity.getEmail(),
                entity.isEnabled(),
                entity.getRemindHour(),
                entity.getRemindMinute());
    }
}
