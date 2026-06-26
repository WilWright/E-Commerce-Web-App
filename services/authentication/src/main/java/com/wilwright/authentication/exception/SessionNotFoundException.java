package com.wilwright.authentication.exception;

import com.wilwright.authentication.exception.handler.ResourceNotFoundException;

public class SessionNotFoundException extends ResourceNotFoundException {
    public SessionNotFoundException(String context) {
        super("Session", context);
    }
}
