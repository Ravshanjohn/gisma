package com.app.backend.service.impl;

import com.app.backend.service.AbstractBaseService;
import com.app.backend.service.AbstractEmailTemplate;
import com.app.backend.service.EmailService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

/**
 * Implements EmailService via Mailtrap's sending API.
 * Demonstrates POLYMORPHISM — this class is substitutable for any other EmailService impl.
 * Demonstrates INHERITANCE — extends AbstractBaseService for logger access.
 */
@Service
public class MailtrapEmailService extends AbstractBaseService implements EmailService {

    private static final String MAILTRAP_API = "https://send.api.mailtrap.io/api/send";

    private final String token;
    private final String senderEmail;
    private final String senderName;
    private final String clientUrl;
    private final RestTemplate rest;
    private final ObjectMapper mapper;

    public MailtrapEmailService(
            @Value("${email.token}") String token,
            @Value("${email.sender}") String senderEmail,
            @Value("${email.sender.name:Academy}") String senderName,
            @Value("${client.url}") String clientUrl,
            RestTemplate rest,
            ObjectMapper mapper) {
        super(MailtrapEmailService.class);
        this.token       = token;
        this.senderEmail = senderEmail;
        this.senderName  = senderName;
        this.clientUrl   = clientUrl;
        this.rest        = rest;
        this.mapper      = mapper;
    }

    @Override
    public boolean sendVerificationEmail(String toEmail, String verificationToken) {
        AbstractEmailTemplate template = new AbstractEmailTemplate("Verify your email", senderName) {
            @Override
            public String buildHtml() {
                String url = clientUrl + "/verify-email/" + verificationToken;
                return wrap("""
                        <h2>Verify your email address</h2>
                        <p>Click the link below to verify your account:</p>
                        <a href="%s" style="display:inline-block;padding:12px 24px;background:#4f46e5;color:#fff;border-radius:6px;text-decoration:none;">
                          Verify Email
                        </a>
                        <p>Link expires in 1 hour.</p>
                        """.formatted(url));
            }
        };
        return send(toEmail, template);
    }

    @Override
    public boolean sendWelcomeEmail(String toEmail) {
        AbstractEmailTemplate template = new AbstractEmailTemplate("Welcome to Academy!", senderName) {
            @Override
            public String buildHtml() {
                return wrap("<h2>Welcome to Academy! 🎉</h2><p>Your account is now verified. Happy coding!</p>");
            }
        };
        return send(toEmail, template);
    }

    @Override
    public boolean sendPasswordResetEmail(String toEmail, String resetUrl) {
        AbstractEmailTemplate template = new AbstractEmailTemplate("Reset your password", senderName) {
            @Override
            public String buildHtml() {
                return wrap("""
                        <h2>Reset your password</h2>
                        <p>Click the button below to reset your password. The link expires in 1 hour.</p>
                        <a href="%s" style="display:inline-block;padding:12px 24px;background:#4f46e5;color:#fff;border-radius:6px;text-decoration:none;">
                          Reset Password
                        </a>
                        """.formatted(resetUrl));
            }
        };
        return send(toEmail, template);
    }

    @Override
    public boolean sendResetSuccessEmail(String toEmail) {
        AbstractEmailTemplate template = new AbstractEmailTemplate("Password Reset Successful", senderName) {
            @Override
            public String buildHtml() {
                return wrap("<h2>Password reset successful</h2><p>Your password has been updated. If you did not make this change, contact support immediately.</p>");
            }
        };
        return send(toEmail, template);
    }

    private boolean send(String toEmail, AbstractEmailTemplate template) {
        try {
            Map<String, Object> body = Map.of(
                "from",    Map.of("email", senderEmail, "name", senderName),
                "to",      List.of(Map.of("email", toEmail)),
                "subject", template.getSubject(),
                "html",    template.buildHtml()
            );

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            headers.setContentType(MediaType.APPLICATION_JSON);

            String json = mapper.writeValueAsString(body);
            HttpEntity<String> req = new HttpEntity<>(json, headers);
            rest.exchange(MAILTRAP_API, HttpMethod.POST, req, String.class);

            logInfo("Email sent to " + toEmail + " [" + template.getSubject() + "]");
            return true;
        } catch (Exception ex) {
            logError("Failed to send email to " + toEmail, ex);
            return false;
        }
    }
}
