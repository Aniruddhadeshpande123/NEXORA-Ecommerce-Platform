package com.nexora.backend.exception;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * The JSON body we return for EVERY error, so the frontend always gets the
 * same shape:
 *
 * {
 *   "timestamp": "2026-12-03T17:20:00",
 *   "status": 404,
 *   "error": "Not Found",
 *   "message": "Product not found with id 999",
 *   "path": "/api/products/999"
 * }
 *
 * fieldErrors is only included for validation errors
 * (@JsonInclude(NON_NULL) hides fields whose value is null).
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, String> fieldErrors
) {
}
