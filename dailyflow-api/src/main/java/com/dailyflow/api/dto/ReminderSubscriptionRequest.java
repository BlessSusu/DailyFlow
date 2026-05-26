package com.dailyflow.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ReminderSubscriptionRequest(
        @NotBlank @Email String email,
        Boolean enabled,
        Integer remindHour,
        Integer remindMinute
) {}
