package com.wilwright.authentication.controllers.v1;

import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.wilwright.authentication.dto.request.owner.SetUserRoleRequest;
import com.wilwright.authentication.http.Headers;
import com.wilwright.authentication.http.Routes;
import com.wilwright.authentication.model.User;
import com.wilwright.authentication.service.AuthService;
import com.wilwright.authentication.service.UserService;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

@RestController
@RequestMapping(Routes.V1)
@AllArgsConstructor
public class OwnerController {

    private final AuthService authService;
    private final UserService userService;

    @PutMapping(Routes.Owner.SET_USER_ROLE)
    public void setRole(@Valid @RequestBody SetUserRoleRequest setUserRoleRequest,
            @RequestHeader(Headers.AUTHORIZATION) String authHeader) {

        authService.HandleDefaultRecentAuthentication(authHeader);

        User user = userService.findUserById(setUserRoleRequest.userId());
        userService.setUserRole(user, setUserRoleRequest.role());
    }
}
