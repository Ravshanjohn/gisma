package com.app.backend.service;

import com.app.backend.dto.request.*;
import com.app.backend.model.User;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Map;

/** Demonstrates INTERFACES — AuthService contract decoupled from HTTP layer. */
public interface AuthService {
    Map<String, Object> login(LoginRequest req, HttpServletResponse response);
    void signup(SignupRequest req);
    void logout(HttpServletRequest request, HttpServletResponse response);
    void forgotPassword(ForgotPasswordRequest req);
    void resetPassword(String token, ResetPasswordRequest req);
    void verifyAccount(String token);
    void resendVerificationEmail(VerifyEmailRequest req);
    User getUser(String userId);
}
