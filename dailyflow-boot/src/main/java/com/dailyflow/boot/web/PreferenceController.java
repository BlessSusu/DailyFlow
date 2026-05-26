package com.dailyflow.boot.web;

import com.dailyflow.api.dto.UserPreferenceResponse;
import com.dailyflow.api.dto.UserPreferenceUpdateRequest;
import com.dailyflow.boot.preference.UserPreferenceService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/preferences")
public class PreferenceController {

    private final UserPreferenceService userPreferenceService;

    public PreferenceController(UserPreferenceService userPreferenceService) {
        this.userPreferenceService = userPreferenceService;
    }

    @GetMapping
    public UserPreferenceResponse get(HttpServletRequest request) {
        return userPreferenceService.get(SessionIds.from(request));
    }

    @PutMapping
    public UserPreferenceResponse update(
            HttpServletRequest request, @Valid @RequestBody UserPreferenceUpdateRequest body) {
        return userPreferenceService.update(SessionIds.from(request), body);
    }
}
