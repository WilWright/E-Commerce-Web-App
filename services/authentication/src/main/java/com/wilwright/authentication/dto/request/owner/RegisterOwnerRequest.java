package com.wilwright.authentication.dto.request.owner;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterOwnerRequest(
    
    @Email
    @NotBlank
    String email,
    
    @NotBlank
    @Size(min = 12, max = 20, message = "Must be 12-20 characters")
    String password,

    @NotBlank
    String secretKey
) {}
