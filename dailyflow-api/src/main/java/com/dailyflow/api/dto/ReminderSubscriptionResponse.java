package com.dailyflow.api.dto;

public record ReminderSubscriptionResponse(
        String email, boolean enabled, int remindHour, int remindMinute) {}
