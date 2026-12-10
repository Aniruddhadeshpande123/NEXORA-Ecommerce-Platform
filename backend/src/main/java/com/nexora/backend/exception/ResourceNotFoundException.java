package com.nexora.backend.exception;

/**
 * Thrown when something the client asked for does not exist
 * (e.g. GET /api/products/999). Mapped to HTTP 404 Not Found.
 *
 * It extends RuntimeException (an "unchecked" exception), so methods do not
 * need "throws ..." in their signatures, and Spring rolls back the
 * @Transactional method automatically when it is thrown.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message); // pass the message to the parent class; read later with getMessage()
    }
}
