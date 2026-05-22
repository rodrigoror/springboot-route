package com.example.routing.exception;

/**
 * Generic exception for routing errors (unknown country, no path, etc.).
 */
public class RoutingException extends RuntimeException {
    public RoutingException(String message) {
        super(message);
    }
}
