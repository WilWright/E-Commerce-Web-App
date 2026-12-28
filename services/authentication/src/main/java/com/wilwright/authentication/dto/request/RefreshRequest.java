package com.wilwright.authentication.dto.request;

import jakarta.validation.constraints.NotBlank;

public record RefreshRequest(

    @NotBlank
    String refreshToken
) {}
