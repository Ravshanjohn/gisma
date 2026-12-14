package com.app.backend.controller;

import com.app.backend.dto.request.*;
import com.app.backend.dto.response.ApiResponse;
import com.app.backend.model.User;
import com.app.backend.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<Map<String, Object>>> login(
            @Valid @RequestBody LoginRequest req,
            HttpServletResponse response) {
        Map<String, Object> user = authService.login(req, response);
        return ResponseEntity.ok(ApiResponse.ok(Map.of("user", user)));
    }

    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<Void>> signup(@Valid @RequestBody SignupRequest req) {
        authService.signup(req);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(HttpServletRequest req, HttpServletResponse resp) {
        authService.logout(req, resp);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<Void>> forgotPassword(@Valid @RequestBody ForgotPasswordRequest req) {
        authService.forgotPassword(req);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @PostMapping("/reset-password/{token}")
    public ResponseEntity<ApiResponse<Void>> resetPassword(
            @PathVariable String token,
            @Valid @RequestBody ResetPasswordRequest req) {
        authService.resetPassword(token, req);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @PostMapping("/email-verification/{token}")
    public ResponseEntity<ApiResponse<Void>> verifyAccount(@PathVariable String token) {
        authService.verifyAccount(token);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @PostMapping("/verify-email")
    public ResponseEntity<ApiResponse<Void>> resendVerificationEmail(
            @Valid @RequestBody VerifyEmailRequest req) {
        authService.resendVerificationEmail(req);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @GetMapping("/get-user")
    public ResponseEntity<ApiResponse<User>> getUser(Authentication auth) {
        String userId = extractUserId(auth);
        return ResponseEntity.ok(ApiResponse.ok(authService.getUser(userId)));
    }

    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<User>> profile(Authentication auth) {
        String userId = extractUserId(auth);
        return ResponseEntity.ok(ApiResponse.ok(authService.getUser(userId)));
    }

    @GetMapping("/device-info")
    public ResponseEntity<ApiResponse<Map<String, String>>> deviceInfo(HttpServletRequest request) {
        String ua = request.getHeader("User-Agent");
        Map<String, String> info = Map.of(
                "userAgent", ua != null ? ua : "Unknown",
                "ip",        request.getRemoteAddr() != null ? request.getRemoteAddr() : "Unknown"
        );
        return ResponseEntity.ok(ApiResponse.ok(info));
    }

    private String extractUserId(Authentication auth) {
        return auth.getName(); // principal name = userId set in JwtAuthFilter
    }
}
