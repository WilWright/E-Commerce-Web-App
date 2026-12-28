package com.wilwright.authentication.dto.response;

public record LoginResponse(
    String accessToken,
    long accessExpiresAtEpochSeconds,
    String refreshToken,
    long refreshExpiresAtEpochSeconds
) {}
