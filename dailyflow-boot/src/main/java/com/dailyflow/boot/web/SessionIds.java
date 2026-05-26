package com.dailyflow.boot.web;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.util.StringUtils;

public final class SessionIds {

    public static final String HEADER = "X-Session-Id";

    private SessionIds() {}

    public static String from(HttpServletRequest request) {
        String id = request.getHeader(HEADER);
        if (!StringUtils.hasText(id)) {
            return "anonymous";
        }
        return id.trim();
    }
}
