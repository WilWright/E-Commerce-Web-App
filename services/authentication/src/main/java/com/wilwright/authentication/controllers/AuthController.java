package com.wilwright.authentication.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.wilwright.authentication.Logger;
import com.wilwright.authentication.dto.request.LoginRequest;
import com.wilwright.authentication.dto.request.RegisterRequest;
import com.wilwright.authentication.dto.response.LoginResponse;
import com.wilwright.authentication.dto.response.RefreshResponse;
import com.wilwright.authentication.http.Cookies;
import com.wilwright.authentication.http.Headers;
import com.wilwright.authentication.http.Routes;
import com.wilwright.authentication.model.AuthToken;
import com.wilwright.authentication.security.user.AuthUserDetails;
import com.wilwright.authentication.service.AuthService;
import com.wilwright.authentication.service.AuthService.TokenResponse;
import com.wilwright.authentication.service.AuthTokenService;
import com.wilwright.authentication.service.UserService;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;

@RestController
@RequestMapping(Routes.HOME)
@AllArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final AuthTokenService authTokenService;
    private final UserService userService;

    @PostMapping(Routes.REFRESH)
    public RefreshResponse refresh(@RequestHeader(Headers.USER_AGENT) String userAgentHeader,
            @NotBlank @CookieValue(Cookies.REFRESH_TOKEN) String refreshToken,
            HttpServletResponse response) {

        AuthToken authToken = authTokenService.findAuthTokenByToken(refreshToken);
        TokenResponse tokenResponse = authService.refreshSession(
            authToken, userAgentHeader);

        Cookies.SetRefreshTokenCookie(response, tokenResponse);

        return new RefreshResponse(tokenResponse.accessToken());
    }

    @PostMapping(Routes.LOGIN)
    public LoginResponse login(@Valid @RequestBody LoginRequest loginRequest,
            @RequestHeader(Headers.USER_AGENT) String userAgentHeader,
            HttpServletResponse response) {

        Logger.debug("Login", loginRequest.email());

        AuthUserDetails userDetails = (AuthUserDetails)userService.login(
            loginRequest.email(), loginRequest.password());

        TokenResponse tokenResponse = authService.createSession(
            userDetails.getUser(), userAgentHeader);

        Cookies.SetRefreshTokenCookie(response, tokenResponse);

        return new LoginResponse(tokenResponse.accessToken());
    }

    @PostMapping(Routes.LOGOUT)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@NotBlank @CookieValue(Cookies.REFRESH_TOKEN) String refreshToken,
            HttpServletResponse response) {

        AuthToken authToken = authTokenService.findAuthTokenByToken(refreshToken);
        authService.revokeSession(authToken);

        Cookies.ClearRefreshTokenCookie(response);
    }

    @PostMapping(Routes.REGISTER)
    @ResponseStatus(HttpStatus.CREATED)
    public void register(@Valid @RequestBody RegisterRequest registerRequest) {
        userService.register(registerRequest.email(), registerRequest.password());
    }
}
