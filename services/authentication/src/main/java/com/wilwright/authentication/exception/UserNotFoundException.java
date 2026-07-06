package com.wilwright.authentication.exception;

public class UserNotFoundException extends ResourceNotFoundException {
    public UserNotFoundException(String context) {
        super("User", context);
    }
}
