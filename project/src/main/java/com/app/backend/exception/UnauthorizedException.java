package com.app.backend.exception;

public class UnauthorizedException extends AppException {
    public UnauthorizedException() {
        super(401, "unauthorized", "Not authorized");
    }
    public UnauthorizedException(String message) {
        super(401, "unauthorized", message);
    }
}
