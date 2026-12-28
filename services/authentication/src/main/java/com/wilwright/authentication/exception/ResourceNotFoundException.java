package com.wilwright.authentication.exception;

import jakarta.servlet.http.HttpServletResponse;

public class ResourceNotFoundException extends ResponseException {
    public ResourceNotFoundException(String resource, String context) {
        super(String.format("%s not found: %s", resource, context), HttpServletResponse.SC_NOT_FOUND,
            "resource_not_found", String.format("%s not found", resource));
    }
}
