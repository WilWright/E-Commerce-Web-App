package com.wilwright.authentication.dto.request;

public record VerifyUserRequest(
    String code,
    String token
) {}
