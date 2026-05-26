package com.dailyflow.boot.web;

import com.dailyflow.api.dto.ReminderSubscriptionRequest;
import com.dailyflow.api.dto.ReminderSubscriptionResponse;
import com.dailyflow.boot.reminder.ReminderService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/reminders")
public class ReminderController {

    private final ReminderService reminderService;

    public ReminderController(ReminderService reminderService) {
        this.reminderService = reminderService;
    }

    @PostMapping("/subscribe")
    public ReminderSubscriptionResponse subscribe(
            HttpServletRequest request, @Valid @RequestBody ReminderSubscriptionRequest body) {
        return reminderService.subscribe(SessionIds.from(request), body);
    }

    @GetMapping
    public ReminderSubscriptionResponse get(HttpServletRequest request) {
        return reminderService.get(SessionIds.from(request));
    }
}
