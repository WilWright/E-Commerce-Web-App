package com.wilwright.authentication.exception;

public class SessionNotFoundException extends ResourceNotFoundException {
    public SessionNotFoundException(String context) {
        super("Session", context);
    }
}
