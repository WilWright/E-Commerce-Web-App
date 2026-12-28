package com.wilwright.authentication.dto.response;

public record RefreshResponse(
    String accessToken,
    long accessExpiresAtEpochSeconds,
    String refreshToken,
    long refreshExpiresAtEpochSeconds
) {}
