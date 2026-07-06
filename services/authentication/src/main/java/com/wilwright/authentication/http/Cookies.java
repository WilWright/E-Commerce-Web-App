package com.wilwright.authentication.http;

import java.time.Instant;

import org.springframework.http.ResponseCookie;

import com.wilwright.authentication.service.AuthService.TokenResponse;

import jakarta.servlet.http.HttpServletResponse;

public class Cookies {

    public static final String REFRESH_TOKEN = "refresh_token";

    public static void SetRefreshTokenCookie(HttpServletResponse response, TokenResponse tokenResponse) {
        String sameSite = "Lax";
        
        switch (tokenResponse.userRole()) {
            case ADMIN:
            case OWNER:
                sameSite = "Strict";
                break;
                
            default:
                break;
        }

        long expiresAtEpochSecond = tokenResponse
            .authToken()
            .getExpiresAt()
            .getEpochSecond();

        long maxAge = expiresAtEpochSecond - Instant.now().getEpochSecond();

        ResponseCookie cookie = ResponseCookie.from(REFRESH_TOKEN, tokenResponse.refreshToken())
            .httpOnly(true)
            .secure(true)
            .sameSite(sameSite)
            .path(Routes.HOME)
            .maxAge(maxAge)
            .build();
        
        response.addHeader(Headers.SET_COOKIE, cookie.toString());
    }

    public static void ClearRefreshTokenCookie(HttpServletResponse response) {
        ResponseCookie cookie = ResponseCookie.from(REFRESH_TOKEN, null)
            .httpOnly(true)
            .secure(true)
            .sameSite("Lax")
            .path(Routes.HOME)
            .maxAge(0)
            .build();
        
        response.addHeader(Headers.SET_COOKIE, cookie.toString());
    }
}
