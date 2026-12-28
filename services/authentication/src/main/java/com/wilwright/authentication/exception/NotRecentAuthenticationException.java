package com.wilwright.authentication.exception;

import java.time.Instant;

import jakarta.servlet.http.HttpServletResponse;

public class NotRecentAuthenticationException extends ResponseException {
    public NotRecentAuthenticationException(int secondsThreshold) {
        super(null, HttpServletResponse.SC_FORBIDDEN, "not_recent_authentication",
            "Must be authenticated since " + Instant.now().minusSeconds(secondsThreshold));
    }
}
