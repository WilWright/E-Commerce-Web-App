package com.wilwright.authentication.dto.request.owner;

import java.util.UUID;

import com.wilwright.authentication.service.UserService.Role;

import jakarta.validation.constraints.NotBlank;

public record SetUserRoleRequest(

    @NotBlank
    UUID userId,
    
    @NotBlank
    Role role
) {}
