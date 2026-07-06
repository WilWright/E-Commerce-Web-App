package com.wilwright.authentication.security;

import java.io.IOException;

import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import com.wilwright.authentication.Logger;
import com.wilwright.authentication.exception.InvalidTokenException;
import com.wilwright.authentication.exception.RevokingAuthenticationException;
import com.wilwright.authentication.http.Cookies;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class AuthEntryPoint implements AuthenticationEntryPoint {

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) 
            throws IOException, ServletException {
                
        if (authException instanceof InvalidTokenException) {
            Cookies.ClearRefreshTokenCookie(response);
        } else if (authException instanceof RevokingAuthenticationException) {
            Cookies.ClearRefreshTokenCookie(response);
        }
        
        Logger.debug("handle auth");
        response.sendError(HttpServletResponse.SC_UNAUTHORIZED, authException.getMessage());
    }
}
