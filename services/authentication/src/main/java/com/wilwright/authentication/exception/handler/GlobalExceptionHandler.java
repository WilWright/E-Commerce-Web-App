package com.wilwright.authentication.exception.handler;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.wilwright.authentication.Logger;
import com.wilwright.authentication.exception.ResponseException;
import lombok.AllArgsConstructor;

@RestControllerAdvice
@AllArgsConstructor
public class GlobalExceptionHandler {

    @ExceptionHandler({
        RuntimeException.class
    })
    public ResponseEntity<?> handleGeneral(Exception ex) {
        Logger.debug("Handle general", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ex.getMessage());
    }

    @ExceptionHandler({
        ResponseException.class
    })
    public ResponseEntity<?> handleResponse(Exception ex) {
        Logger.debug("Handle response", ex);
        return ((ResponseException)ex).getResponse();
    }
}
