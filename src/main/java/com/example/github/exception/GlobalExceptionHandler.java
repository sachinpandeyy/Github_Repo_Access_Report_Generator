package com.example.github.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(WebClientResponseException.class)
    public ResponseEntity<Map<String, String>> handleWebClientExceptions(WebClientResponseException ex) {
        HttpStatus status = HttpStatus.resolve(ex.getStatusCode().value());
        if (status == null) status = HttpStatus.INTERNAL_SERVER_ERROR;

        String message = "External API Error";
        if (status == HttpStatus.UNAUTHORIZED) {
            message = "Authentication failed. Please check if your GITHUB_TOKEN is properly configured and valid.";
        } else if (status == HttpStatus.FORBIDDEN) {
            message = "Access Forbidden by GitHub. You might be rate-limited or your token lacks permissions.";
        } else if (status == HttpStatus.NOT_FOUND) {
            message = "Organization or Resource not found on GitHub.";
        }

        return ResponseEntity.status(status).body(Map.of(
            "error", message,
            "details", ex.getResponseBodyAsString()
        ));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleGeneralExceptions(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
            "error", "An internal error occurred",
            "message", ex.getMessage() != null ? ex.getMessage() : "Unknown error"
        ));
    }
}
