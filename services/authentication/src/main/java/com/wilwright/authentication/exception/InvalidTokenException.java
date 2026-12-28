package com.wilwright.authentication.exception;

import jakarta.servlet.http.HttpServletResponse;

public class InvalidTokenException extends ResponseException {

    public enum InvalidTokenError {
        TOKEN_EXPIRED,
        TOKEN_INVALID;
    }

    public InvalidTokenException(InvalidTokenError error, String message) {
        super(message, HttpServletResponse.SC_UNAUTHORIZED, error.toString(), null);
    }
    public InvalidTokenException(InvalidTokenError error, String message, String responseMessage) {
        super(message, HttpServletResponse.SC_UNAUTHORIZED, error.toString(), responseMessage);
    }
}
