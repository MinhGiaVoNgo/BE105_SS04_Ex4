package com.ecommerce.orderservice.exception;

import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponseError> handleBadRequest(IllegalArgumentException ex) {
        HttpStatus status = HttpStatus.BAD_REQUEST;
        return ResponseEntity.status(status).body(
                new ApiResponseError(LocalDateTime.now(), status.value(), status.getReasonPhrase(), ex.getMessage())
        );
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponseError> handleNotFound(ResourceNotFoundException ex) {
        HttpStatus status = HttpStatus.NOT_FOUND;
        return ResponseEntity.status(status).body(
                new ApiResponseError(LocalDateTime.now(), status.value(), status.getReasonPhrase(), ex.getMessage())
        );
    }

    @ExceptionHandler(ServiceUnavailableException.class)
    public ResponseEntity<ApiResponseError> handleServiceUnavailable(ServiceUnavailableException ex) {
        HttpStatus status = HttpStatus.SERVICE_UNAVAILABLE;
        return ResponseEntity.status(status).body(
                new ApiResponseError(LocalDateTime.now(), status.value(), status.getReasonPhrase(), ex.getMessage())
        );
    }

    @ExceptionHandler({DataAccessException.class, Exception.class})
    public ResponseEntity<ApiResponseError> handleInternalServerError(Exception ex) {
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        return ResponseEntity.status(status).body(
                new ApiResponseError(
                        LocalDateTime.now(),
                        status.value(),
                        status.getReasonPhrase(),
                        "Failed to process order: " + ex.getMessage()
                )
        );
    }
}
