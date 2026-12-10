package com.nexora.backend.exception;

/**
 * Thrown when the request is well-formed but breaks a business rule
 * (e.g. original price lower than the selling price). Mapped to HTTP 400.
 */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
