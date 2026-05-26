package com.dailyflow.boot.reminder;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "reminder_subscription")
public class ReminderSubscriptionEntity {

    @Id
    @Column(name = "session_id", length = 64)
    private String sessionId;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private boolean enabled = true;

    @Column(name = "remind_hour", nullable = false)
    private int remindHour = 17;

    @Column(name = "remind_minute", nullable = false)
    private int remindMinute = 30;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public int getRemindHour() {
        return remindHour;
    }

    public void setRemindHour(int remindHour) {
        this.remindHour = remindHour;
    }

    public int getRemindMinute() {
        return remindMinute;
    }

    public void setRemindMinute(int remindMinute) {
        this.remindMinute = remindMinute;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
