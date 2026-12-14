package com.app.backend.dto.response;

/**
 * Uniform envelope for all API responses:  { data: T, error: null } or { data: null, error: {...} }
 * Mirrors the Node.js backend response shape so the Next.js frontend needs no changes.
 */
public class ApiResponse<T> {

    private T data;
    private ErrorInfo error;

    private ApiResponse(T data, ErrorInfo error) {
        this.data  = data;
        this.error = error;
    }

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(data, null);
    }

    public static <T> ApiResponse<T> error(String code, String message) {
        return new ApiResponse<>(null, new ErrorInfo(code, message));
    }

    public T getData() { return data; }
    public ErrorInfo getError() { return error; }

    public static class ErrorInfo {
        private final String code;
        private final String message;

        public ErrorInfo(String code, String message) {
            this.code    = code;
            this.message = message;
        }

        public String getCode() { return code; }
        public String getMessage() { return message; }
    }
}
