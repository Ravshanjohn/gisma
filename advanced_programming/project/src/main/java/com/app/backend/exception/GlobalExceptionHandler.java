package com.app.backend.exception;

import com.app.backend.dto.response.ApiResponse;
import com.app.backend.util.ApplicationLogger;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Demonstrates EXCEPTION HANDLING: centralised handler for all custom and unexpected exceptions.
 * Uses @RestControllerAdvice (AOP) so controllers stay clean of error-mapping boilerplate.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private final ApplicationLogger logger = new ApplicationLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(AppException.class)
    public ResponseEntity<ApiResponse<Void>> handleAppException(AppException ex) {
        logger.warn("AppException [" + ex.getErrorCode() + "]: " + ex.getMessage());
        return ResponseEntity
                .status(ex.getHttpStatus())
                .body(ApiResponse.error(ex.getErrorCode(), ex.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGenericException(Exception ex) {
        logger.error("Unhandled exception: " + ex.getMessage(), ex);
        return ResponseEntity
                .status(500)
                .body(ApiResponse.error("internal_error", "An unexpected error occurred"));
    }
}
