package com.wilwright.authentication.dto.request;

import jakarta.validation.constraints.NotBlank;

public record ReauthenticateRequest(

    @NotBlank
    String email,
    
    @NotBlank
    String password
) {}
