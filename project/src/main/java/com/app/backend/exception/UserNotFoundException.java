package com.app.backend.exception;

public class UserNotFoundException extends AppException {
    public UserNotFoundException() {
        super(404, "user_not_found", "User not found");
    }
    public UserNotFoundException(String message) {
        super(404, "user_not_found", message);
    }
}
