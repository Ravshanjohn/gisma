package com.app.backend.service;

/**
 * Interface — demonstrates ABSTRACTION via interfaces.
 * Any email provider can implement this contract without changing callers.
 */
public interface EmailService {
    boolean sendVerificationEmail(String toEmail, String token);
    boolean sendWelcomeEmail(String toEmail);
    boolean sendPasswordResetEmail(String toEmail, String resetUrl);
    boolean sendResetSuccessEmail(String toEmail);
}
