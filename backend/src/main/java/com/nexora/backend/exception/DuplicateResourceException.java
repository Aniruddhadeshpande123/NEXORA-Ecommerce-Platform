package com.nexora.backend.exception;

/**
 * Thrown when the client tries to create something that already exists
 * (e.g. a second product with the same name). Mapped to HTTP 409 Conflict.
 */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
