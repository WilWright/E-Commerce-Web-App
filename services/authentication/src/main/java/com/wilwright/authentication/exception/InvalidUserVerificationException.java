package com.wilwright.authentication.exception;

import jakarta.servlet.http.HttpServletResponse;

public class InvalidUserVerificationException extends ResponseException {
    public InvalidUserVerificationException(String message) {
        super(message, HttpServletResponse.SC_BAD_REQUEST, "invalid_user_verification", null);
    }
}
