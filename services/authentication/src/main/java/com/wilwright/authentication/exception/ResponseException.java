package com.wilwright.authentication.exception;

import org.springframework.http.ResponseEntity;

import lombok.Getter;

public class ResponseException extends RuntimeException {

    public record Response(
        String error,
        String message
    ) {}

    @Getter
    private final int statusCode;

    @Getter
    private final String error;

    @Getter
    private final String responseMessage;

    public ResponseException(String message, int statusCode, String error, String responseMessage) {
        super(String.format("Response Error: %s | %s (%d) - %s", message, error, statusCode, responseMessage));

        this.statusCode = statusCode;
        this.error = error;
        this.responseMessage = responseMessage;
    }

    public ResponseEntity<Response> getResponse() {
        return ResponseEntity
            .status(statusCode)
            .body(new Response(error, responseMessage));
    }
}
