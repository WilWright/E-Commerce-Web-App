package com.wilwright.authentication.exception.handler;

import java.io.IOException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.wilwright.authentication.Logger;
import com.wilwright.authentication.exception.InvalidTokenException;
import com.wilwright.authentication.exception.RevokingAuthenticationException;
import com.wilwright.authentication.security.AuthEntryPoint;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;

@RestControllerAdvice
@AllArgsConstructor
public class GlobalExceptionHandler {

    private final AuthEntryPoint authEntryPoint;

    @ExceptionHandler({
        RuntimeException.class
    })
    public ResponseEntity<?> handleGeneral(Exception ex) {
        Logger.debug("handle general");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }

    @ExceptionHandler(InvalidTokenException.class)
    public void handleInvalidToken(AuthenticationException ex,
            HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {

        Logger.debug("handle invalid token");
        authEntryPoint.commence(request, response, ex);
    }

    @ExceptionHandler(RevokingAuthenticationException.class)
    public void handleRevokingAuthentication(AuthenticationException ex,
            HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {

        Logger.debug("handle revoking");
        authEntryPoint.commence(request, response, ex);
    }
}
