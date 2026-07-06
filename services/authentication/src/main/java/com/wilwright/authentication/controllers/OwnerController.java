package com.wilwright.authentication.controllers;

import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.wilwright.authentication.dto.request.owner.SetUserRoleRequest;
import com.wilwright.authentication.http.Routes;
import com.wilwright.authentication.service.UserService;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

@RestController
@RequestMapping(Routes.Auth.OWNER)
@AllArgsConstructor
public class OwnerController {

    private final UserService userService;

    @PutMapping(Routes.Auth.Owner.SET_USER_ROLE)
    public void setRole(@Valid @RequestBody SetUserRoleRequest setUserRoleRequest) {
        userService.setUserRole(setUserRoleRequest.userId(), setUserRoleRequest.role());
    }
}
