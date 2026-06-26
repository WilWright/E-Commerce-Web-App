package com.wilwright.authentication.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.wilwright.authentication.dto.request.LoginRequest;
import com.wilwright.authentication.dto.request.LogoutRequest;
import com.wilwright.authentication.dto.request.RefreshRequest;
import com.wilwright.authentication.dto.request.RegisterRequest;
import com.wilwright.authentication.dto.response.JwksResponse;
import com.wilwright.authentication.dto.response.LoginResponse;
import com.wilwright.authentication.dto.response.RefreshResponse;
import com.wilwright.authentication.http.Headers;
import com.wilwright.authentication.http.Routes;
import com.wilwright.authentication.security.keys.KeyProvider;
import com.wilwright.authentication.service.AuthService;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

@RestController
@RequestMapping(Routes.HOME)
@AllArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final KeyProvider keyProvider;

    @GetMapping(Routes.JWKS)
    public JwksResponse getJwks() {
        String jwks = keyProvider.getKeySnapshot().getJwks();
        return new JwksResponse(jwks);
    }

    @PostMapping(Routes.REFRESH)
    public RefreshResponse refresh(@Valid @RequestBody RefreshRequest refreshRequest,
            @RequestHeader(Headers.USER_AGENT) String userAgentHeader) {

        RefreshResponse refreshResponse = authService.refresh(
            refreshRequest.refreshToken(),
            userAgentHeader);

        return refreshResponse;
    }

    @PostMapping(Routes.LOGIN)
    public LoginResponse login(@Valid @RequestBody LoginRequest loginRequest,
            @RequestHeader(Headers.USER_AGENT) String userAgentHeader) {

        LoginResponse loginResponse = authService.login(
            loginRequest.email(),
            loginRequest.password(),
            userAgentHeader);

        return loginResponse;
    }

    @PostMapping(Routes.LOGOUT)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@Valid @RequestBody LogoutRequest logoutRequest) {
        authService.logout(logoutRequest.refreshToken());
    }

    @PostMapping(Routes.REGISTER)
    @ResponseStatus(HttpStatus.CREATED)
    public void register(@Valid @RequestBody RegisterRequest registerRequest) {
        authService.register(registerRequest.email(), registerRequest.password());
    }
}
