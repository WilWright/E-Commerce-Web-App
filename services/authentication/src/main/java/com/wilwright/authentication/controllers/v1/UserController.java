package com.wilwright.authentication.controllers.v1;

import java.util.UUID;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.wilwright.authentication.dto.request.user.ChangeEmailRequest;
import com.wilwright.authentication.dto.request.user.ChangePasswordRequest;
import com.wilwright.authentication.http.Headers;
import com.wilwright.authentication.http.Routes;
import com.wilwright.authentication.model.User;
import com.wilwright.authentication.model.AuthToken.RevocationReason;
import com.wilwright.authentication.security.config.SecurityConfig;
import com.wilwright.authentication.security.jwt.JwtMapper;
import com.wilwright.authentication.service.AuthService;
import com.wilwright.authentication.service.UserService;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

@RestController
@RequestMapping(Routes.V1)
@AllArgsConstructor
public class UserController {

    private final JwtMapper jwtMapper;

    private final AuthService authService;
    private final UserService userService;

    @PostMapping(Routes.User.LOGOUT)
    public void logout(@RequestHeader(Headers.AUTHORIZATION) String authHeader) {
        UUID sessionId = jwtMapper.getSessionIdFromAuthHeader(authHeader, true);
        authService.revokeSession(sessionId, RevocationReason.LOGOUT);
    }

    @PostMapping(Routes.User.SEND_VERIFICATION)
    public void sendUserVerification(@RequestHeader(Headers.AUTHORIZATION) String _authHeader) {
        User user = SecurityConfig.getAuthenticatedUserFromContext(true);
        userService.sendUserVerification(user);
    }

    @PostMapping(Routes.User.CHANGE_EMAIL)
    public void changeEmail(@Valid @RequestBody ChangeEmailRequest changeEmailRequest,
            @RequestHeader(Headers.AUTHORIZATION) String authHeader) {

        authService.HandleDefaultRecentAuthentication(authHeader);

        User user = SecurityConfig.getAuthenticatedUserFromContext(true);
        userService.changeEmail(user, changeEmailRequest.newEmail());
    }

    @PostMapping(Routes.User.CHANGE_PASSWORD)
    public void changePassword(@Valid @RequestBody ChangePasswordRequest changePasswordRequest,
            @RequestHeader(Headers.AUTHORIZATION) String authHeader) {

        authService.HandleDefaultRecentAuthentication(authHeader);

        User user = SecurityConfig.getAuthenticatedUserFromContext(true);
        userService.changePassword(user, changePasswordRequest.oldPassword(), changePasswordRequest.newPassword());

        UUID sessionId = jwtMapper.getSessionIdFromAuthHeader(authHeader, true);
        authService.revokeSession(sessionId, RevocationReason.PASSWORD_CHANGED);
    }
}
