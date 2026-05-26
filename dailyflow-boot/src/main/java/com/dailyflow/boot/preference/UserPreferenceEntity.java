package com.dailyflow.boot.preference;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "user_preferences")
public class UserPreferenceEntity {

    @Id
    @Column(name = "session_id", length = 64)
    private String sessionId;

    @Column(length = 16)
    private String role;

    @Column(name = "report_type", length = 16)
    private String reportType;

    @Column(length = 32)
    private String tone;

    @Column(length = 32)
    private String style;

    @Column(name = "busy_level")
    private Integer busyLevel;

    @Column(length = 16)
    private String engine;

    @Column(name = "model_profile", length = 64)
    private String modelProfile;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getReportType() {
        return reportType;
    }

    public void setReportType(String reportType) {
        this.reportType = reportType;
    }

    public String getTone() {
        return tone;
    }

    public void setTone(String tone) {
        this.tone = tone;
    }

    public String getStyle() {
        return style;
    }

    public void setStyle(String style) {
        this.style = style;
    }

    public Integer getBusyLevel() {
        return busyLevel;
    }

    public void setBusyLevel(Integer busyLevel) {
        this.busyLevel = busyLevel;
    }

    public String getEngine() {
        return engine;
    }

    public void setEngine(String engine) {
        this.engine = engine;
    }

    public String getModelProfile() {
        return modelProfile;
    }

    public void setModelProfile(String modelProfile) {
        this.modelProfile = modelProfile;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
