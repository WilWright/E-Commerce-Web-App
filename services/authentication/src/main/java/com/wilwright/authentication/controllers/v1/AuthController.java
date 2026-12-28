package com.wilwright.authentication.controllers.v1;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.wilwright.authentication.Logger;
import com.wilwright.authentication.dto.request.LoginRequest;
import com.wilwright.authentication.dto.request.RefreshRequest;
import com.wilwright.authentication.dto.request.RegisterRequest;
import com.wilwright.authentication.dto.request.VerifyUserRequest;
import com.wilwright.authentication.dto.request.owner.RegisterOwnerRequest;
import com.wilwright.authentication.dto.response.LoginResponse;
import com.wilwright.authentication.dto.response.RefreshResponse;
import com.wilwright.authentication.exception.InvalidUserVerificationException;
import com.wilwright.authentication.http.Headers;
import com.wilwright.authentication.http.Routes;
import com.wilwright.authentication.model.AuthToken;
import com.wilwright.authentication.security.user.AuthUserDetails;
import com.wilwright.authentication.service.AuthService;
import com.wilwright.authentication.service.AuthService.TokenResponse;
import com.wilwright.authentication.service.AuthTokenService;
import com.wilwright.authentication.service.UserService;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

@RestController
@RequestMapping(Routes.V1)
@AllArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final AuthTokenService authTokenService;
    private final UserService userService;

    @PostMapping(Routes.REFRESH)
    public RefreshResponse refresh(@Valid @RequestBody RefreshRequest refreshRequest,
            @RequestHeader(Headers.USER_AGENT) String userAgentHeader) {

        AuthToken authToken = authTokenService.findAuthTokenByToken(refreshRequest.refreshToken());
        TokenResponse tokenResponse = authService.refreshSession(
            authToken, userAgentHeader);

        return new RefreshResponse(
            tokenResponse.accessToken(),
            tokenResponse.accessExpiresAt().getEpochSecond(),
            tokenResponse.refreshToken(),
            tokenResponse.refreshExpiresAt().getEpochSecond()
        );
    }

    @PostMapping(Routes.LOGIN)
    public LoginResponse login(@Valid @RequestBody LoginRequest loginRequest,
            @RequestHeader(Headers.USER_AGENT) String userAgentHeader) {

        Logger.debug("Login", loginRequest.email());

        AuthUserDetails userDetails = (AuthUserDetails)userService.login(
            loginRequest.email(), loginRequest.password());

        TokenResponse tokenResponse = authService.createSession(
            userDetails.getUser(), userAgentHeader);

        return new LoginResponse(
            tokenResponse.accessToken(),
            tokenResponse.accessExpiresAt().getEpochSecond(),
            tokenResponse.refreshToken(),
            tokenResponse.refreshExpiresAt().getEpochSecond()
        );
    }

    @PostMapping(Routes.REGISTER)
    @ResponseStatus(HttpStatus.CREATED)
    public void register(@Valid @RequestBody RegisterRequest registerRequest) {
        userService.register(registerRequest.email(), registerRequest.password());
    }

    @PostMapping(Routes.REGISTER_OWNER)
    @ResponseStatus(HttpStatus.CREATED)
    public void registerOwner(@Valid @RequestBody RegisterOwnerRequest registerOwnerRequest) {
        userService.registerOwner(registerOwnerRequest.email(), registerOwnerRequest.password(), 
            registerOwnerRequest.secretKey());
    }

    @PostMapping(Routes.VERIFY_USER)
    public void verifyUser(@Valid @RequestBody VerifyUserRequest verifyUserRequest) {

        if (verifyUserRequest.code() != null) {
            userService.verifyUserByCode(verifyUserRequest.code());
            return;    
        }

        if (verifyUserRequest.token() != null) {
            userService.verifyUserByToken(verifyUserRequest.token());
            return;
        }

        throw new InvalidUserVerificationException("Invalid code or token");
    }
}
