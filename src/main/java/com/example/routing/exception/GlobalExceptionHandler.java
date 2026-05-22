package com.example.routing.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * Translates {@link RoutingException} into a JSON error response with HTTP 400.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RoutingException.class)
    public ResponseEntity<Map<String, Object>> handleRoutingException(RoutingException ex) {
        Map<String, Object> body = new HashMap<>();
        body.put("error", ex.getMessage());
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("timestamp", Instant.now().toString());
        return ResponseEntity.badRequest().body(body);
    }
}
