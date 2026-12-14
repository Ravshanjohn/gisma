package com.app.backend.exception;

/**
 * Root of the custom exception hierarchy.
 * Demonstrates INHERITANCE: all specific exceptions extend this class.
 * Demonstrates EXCEPTION HANDLING: carries HTTP status + error code for clean API responses.
 */
public class AppException extends RuntimeException {

    private final int httpStatus;
    private final String errorCode;

    public AppException(int httpStatus, String errorCode, String message) {
        super(message);
        this.httpStatus = httpStatus;
        this.errorCode = errorCode;
    }

    public AppException(int httpStatus, String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.httpStatus = httpStatus;
        this.errorCode = errorCode;
    }

    public int getHttpStatus() { return httpStatus; }
    public String getErrorCode() { return errorCode; }
}
