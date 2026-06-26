package com.wilwright.authentication.exception;

import com.wilwright.authentication.exception.handler.ResourceNotFoundException;

public class UserNotFoundException extends ResourceNotFoundException {
    public UserNotFoundException(String context) {
        super("User", context);
    }
}
