package com.nexora.payment.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log =
        LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<?> handleStatus(
        ResponseStatusException ex
    ) {

        int status = ex.getStatusCode().value();

        String message = status >= 500
            ? "Service temporarily unavailable"
            : ex.getReason();

        return error(status, message);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleValidation(
        MethodArgumentNotValidException ex
    ) {

        Map<String, String> fields =
            new LinkedHashMap<>();

        ex.getBindingResult()
            .getFieldErrors()
            .forEach(field ->
                fields.put(
                    field.getField(),
                    field.getDefaultMessage()
                )
            );

        Map<String, Object> body =
            new LinkedHashMap<>();

        body.put("timestamp", Instant.now());
        body.put("status", 400);
        body.put("message", "Validation failed");
        body.put("errors", fields);

        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<?> handleInvalidJson(
        HttpMessageNotReadableException ex
    ) {

        return error(400, "Invalid request body");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<?> handleConflict(
        DataIntegrityViolationException ex
    ) {

        return error(409, "Order data conflict");
    }

    @ExceptionHandler(RestClientResponseException.class)
    public ResponseEntity<?> handleUpstreamResponse(
        RestClientResponseException ex
    ) {

        int status = ex.getStatusCode().value();

        if (status == 404) {
            return error(404, "Requested resource not found");
        }

        if (status == 409) {
            return error(409, "Inventory conflict");
        }

        return error(503, "Dependent service unavailable");
    }

    @ExceptionHandler(RestClientException.class)
    public ResponseEntity<?> handleServiceUnavailable(
        RestClientException ex
    ) {

        return error(503, "Dependent service unavailable");
    }

    private ResponseEntity<?> error(
        int status,
        String message
    ) {

        Map<String, Object> body =
            new LinkedHashMap<>();

        body.put("timestamp", Instant.now());
        body.put("status", status);
        body.put(
            "message",
            message == null ? "Request failed" : message
        );

        return ResponseEntity.status(status).body(body);
    }
}
