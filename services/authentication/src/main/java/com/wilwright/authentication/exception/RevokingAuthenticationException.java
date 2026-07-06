package com.wilwright.authentication.exception;

import org.springframework.security.core.AuthenticationException;

public class RevokingAuthenticationException extends AuthenticationException {
    public RevokingAuthenticationException(String message) {
        super(message);
    }
}
