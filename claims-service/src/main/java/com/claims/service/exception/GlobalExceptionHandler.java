package com.claims.service.exception;

import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>>
            handleResponseStatus(
                ResponseStatusException exception) {

        return ResponseEntity
            .status(exception.getStatusCode())
            .body(
                error(
                    exception.getStatusCode().value(),
                    exception.getReason()
                )
            );
    }


    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>>
            handleAccessDenied(
                AccessDeniedException exception) {

        return ResponseEntity
            .status(HttpStatus.FORBIDDEN)
            .body(
                error(
                    403,
                    "You are not authorised to perform this operation"
                )
            );
    }


    @ExceptionHandler(
        OptimisticLockingFailureException.class
    )
    public ResponseEntity<Map<String, Object>>
            handleOptimisticLock(
                OptimisticLockingFailureException exception) {

        return ResponseEntity
            .status(HttpStatus.CONFLICT)
            .body(
                error(
                    409,
                    "Claim was updated by another user. "
                    + "Refresh and try again."
                )
            );
    }


    @ExceptionHandler(
        MethodArgumentNotValidException.class
    )
    public ResponseEntity<Map<String, Object>>
            handleValidation(
                MethodArgumentNotValidException exception) {

        Map<String, String> fields =
            new LinkedHashMap<>();

        exception.getBindingResult()
            .getFieldErrors()
            .forEach(fieldError ->
                fields.putIfAbsent(
                    fieldError.getField(),
                    fieldError.getDefaultMessage()
                )
            );

        Map<String, Object> response =
            error(400, "Request validation failed");

        response.put("errors", fields);

        return ResponseEntity
            .badRequest()
            .body(response);
    }


    private Map<String, Object> error(
            int status,
            String message) {

        Map<String, Object> response =
            new LinkedHashMap<>();

        response.put("timestamp", Instant.now());
        response.put("status", status);
        response.put("message", message);

        return response;
    }
}