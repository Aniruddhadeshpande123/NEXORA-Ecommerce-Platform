package com.nexora.auth.exception;

/**
 * Thrown when login fails (wrong email or password). Mapped to HTTP 401.
 */
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }
}

