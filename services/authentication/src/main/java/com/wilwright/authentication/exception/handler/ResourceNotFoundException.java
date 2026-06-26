package com.wilwright.authentication.exception.handler;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String resource, String context) {
        super(String.format("%s not found: %s", resource, context));
    }
}
