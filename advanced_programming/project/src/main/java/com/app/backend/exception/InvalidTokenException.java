package com.app.backend.exception;

public class InvalidTokenException extends AppException {
    public InvalidTokenException() {
        super(400, "invalid_token", "Invalid or expired token");
    }
    public InvalidTokenException(String message) {
        super(400, "invalid_token", message);
    }
}
