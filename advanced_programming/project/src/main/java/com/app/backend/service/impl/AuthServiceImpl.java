package com.app.backend.service.impl;

import com.app.backend.dto.request.*;
import com.app.backend.exception.*;
import com.app.backend.model.User;
import com.app.backend.service.AbstractBaseService;
import com.app.backend.service.AuthService;
import com.app.backend.service.EmailService;
import com.app.backend.supabase.SupabaseClient;
import com.app.backend.util.HashUtil;
import com.app.backend.util.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.util.*;

/**
 * Demonstrates INHERITANCE (extends AbstractBaseService) and
 * POLYMORPHISM (implements AuthService interface — runtime dispatch via Spring DI).
 */
@Service
public class AuthServiceImpl extends AbstractBaseService implements AuthService {

    private static final int COOKIE_MAX_AGE = 7 * 24 * 60 * 60; // 7 days in seconds

    private final SupabaseClient supabase;
    private final JwtUtil jwtUtil;
    private final EmailService emailService;
    private final BCryptPasswordEncoder bcrypt;
    private final ObjectMapper mapper;
    private final String clientUrl;
    private final boolean isProduction;

    public AuthServiceImpl(
            SupabaseClient supabase,
            JwtUtil jwtUtil,
            EmailService emailService,
            BCryptPasswordEncoder bcrypt,
            ObjectMapper mapper,
            @Value("${client.url}") String clientUrl,
            @Value("${spring.profiles.active:development}") String profile) {
        super(AuthServiceImpl.class);
        this.supabase     = supabase;
        this.jwtUtil      = jwtUtil;
        this.emailService = emailService;
        this.bcrypt       = bcrypt;
        this.mapper       = mapper;
        this.clientUrl    = clientUrl;
        this.isProduction = "production".equals(profile);
    }

    @Override
    public Map<String, Object> login(LoginRequest req, HttpServletResponse response) {
        String email = req.getEmail().trim().toLowerCase();

        Map<String, Object> user = supabase.from("users")
                .select("id,first_name,last_name,email,password,avatar,balance,is_verified,active_status,created_at,deleted_at")
                .eq("email", email)
                .maybeSingle();

        if (user == null) {
            throw new AppException(400, "invalid_credentials", "Invalid email or password");
        }

        String storedHash = (String) user.get("password");
        if (storedHash == null || !bcrypt.matches(req.getPassword(), storedHash)) {
            throw new AppException(400, "invalid_credentials", "Invalid email or password");
        }

        Boolean isVerified = (Boolean) user.get("is_verified");
        if (Boolean.FALSE.equals(isVerified)) {
            throw new AppException(403, "email_not_verified", "Email is not verified. Please check your inbox.");
        }

        if (user.get("deleted_at") != null) {
            throw new AppException(403, "account_deactivated",
                    "Account is " + user.get("active_status") + ". Please contact support.");
        }

        String userId = String.valueOf(user.get("id"));
        String token  = jwtUtil.generateToken(userId);
        setJwtCookie(response, token);

        // Store session token in DB
        try {
            OffsetDateTime expiresAt = OffsetDateTime.now().plusDays(7);
            supabase.from("tokens").insert(Map.of(
                    "token",      token,
                    "expires_at", expiresAt.toString(),
                    "token_type", "cookie_token_login"
            ));
        } catch (Exception ex) {
            logWarn("Could not persist login token: " + ex.getMessage());
        }

        logInfo("User logged in: " + email);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id",         userId);
        result.put("first_name", user.get("first_name"));
        result.put("last_name",  user.get("last_name"));
        result.put("email",      user.get("email"));
        result.put("balance",    user.getOrDefault("balance", 0));
        result.put("avatar",     user.get("avatar"));
        result.put("is_verified", isVerified);
        result.put("created_at", user.get("created_at"));
        return result;
    }

    @Override
    public void signup(SignupRequest req) {
        String email     = req.getEmail().trim().toLowerCase();
        String firstName = req.getFirst_name().trim();
        String lastName  = req.getLast_name() != null ? req.getLast_name().trim() : null;

        Map<String, Object> existing = supabase.from("users")
                .select("id")
                .eq("email", email)
                .maybeSingle();

        if (existing != null) {
            throw new AppException(409, "user_exists",
                    "Email verification sent if account does not exist. Please check your inbox.");
        }

        String hashedPassword = bcrypt.encode(req.getPassword());

        Map<String, Object> newUserBody = new LinkedHashMap<>();
        newUserBody.put("first_name", firstName);
        newUserBody.put("last_name",  lastName);
        newUserBody.put("email",      email);
        newUserBody.put("password",   hashedPassword);

        Map<String, Object> newUser = supabase.from("users").insert(newUserBody);
        String userId = String.valueOf(newUser.get("id"));

        String token       = generateSecureToken();
        String hashedToken = HashUtil.sha256(token);
        OffsetDateTime exp = OffsetDateTime.now().plusHours(1);

        Map<String, Object> rpcParams = Map.of(
                "param_user_id",    userId,
                "param_token",      hashedToken,
                "param_token_type", "verify_account_email",
                "param_expires_at", exp.toString()
        );
        supabase.rpc("insert_token").execute(rpcParams);

        boolean sent = emailService.sendVerificationEmail(email, token);
        if (!sent) throw new AppException(500, "email_failed", "Verification email not sent");

        logInfo("New user registered: " + email);
    }

    @Override
    public void logout(HttpServletRequest request, HttpServletResponse response) {
        String token = extractJwtCookie(request);
        if (token != null) {
            try {
                supabase.from("tokens")
                        .eq("token", token)
                        .eq("token_type", "cookie_token_login")
                        .update(Map.of("revoked", true));
            } catch (Exception ex) {
                logWarn("Could not revoke token during logout: " + ex.getMessage());
            }
        }
        clearJwtCookie(response);
    }

    @Override
    public void forgotPassword(ForgotPasswordRequest req) {
        String email = req.getEmail().trim().toLowerCase();

        Map<String, Object> user = supabase.from("users")
                .select("id,is_verified,deleted_at")
                .eq("email", email)
                .maybeSingle();

        if (user == null) throw new UserNotFoundException();
        if (Boolean.FALSE.equals(user.get("is_verified"))) {
            throw new AppException(403, "email_not_verified", "Email is not verified");
        }
        if (user.get("deleted_at") != null) {
            throw new AppException(403, "account_deactivated", "Account is deactivated");
        }

        Object canSend = supabase.rpc("can_send_email").execute(Map.of(
                "param_user_id",   String.valueOf(user.get("id")),
                "param_email_type", "reset_password_account_email",
                "param_email",     email
        ));

        if (!Boolean.TRUE.equals(canSend)) {
            throw new AppException(400, "email_limit_reached", "Email limit reached or cooldown active");
        }

        String token       = generateSecureToken();
        String hashedToken = HashUtil.sha256(token);
        supabase.rpc("insert_token").execute(Map.of(
                "param_user_id",    String.valueOf(user.get("id")),
                "param_token",      hashedToken,
                "param_token_type", "update_account_password",
                "param_expires_at", OffsetDateTime.now().plusHours(1).toString()
        ));

        String resetUrl = clientUrl + "/reset-password/" + token;
        boolean sent = emailService.sendPasswordResetEmail(email, resetUrl);
        if (!sent) throw new AppException(500, "email_failed", "Password reset email not sent");
    }

    @Override
    public void resetPassword(String token, ResetPasswordRequest req) {
        if (token == null || token.isBlank()) throw new InvalidTokenException();

        String hashedToken = HashUtil.sha256(token);
        Object result = supabase.rpc("consume_token").execute(Map.of(
                "param_token",      hashedToken,
                "param_token_type", "update_account_password"
        ));

        String userId = extractUserIdFromTokenResult(result);
        String hashedPassword = bcrypt.encode(req.getNew_password());

        Map<String, Object> updated = supabase.from("users")
                .select("email")
                .eq("id", userId)
                .update(Map.of("password", hashedPassword, "updated_at", OffsetDateTime.now().toString()));

        emailService.sendResetSuccessEmail((String) updated.get("email"));
        logInfo("Password reset for user: " + userId);
    }

    @Override
    public void verifyAccount(String token) {
        if (token == null || token.isBlank()) throw new InvalidTokenException();

        String hashedToken = HashUtil.sha256(token);
        Object result = supabase.rpc("consume_token").execute(Map.of(
                "param_token",      hashedToken,
                "param_token_type", "verify_account_email"
        ));

        String userId = extractUserIdFromTokenResult(result);

        Map<String, Object> updated = supabase.from("users")
                .select("email,first_name")
                .eq("id", userId)
                .update(Map.of(
                        "is_verified",   true,
                        "active_status", "active",
                        "updated_at",    OffsetDateTime.now().toString()
                ));

        emailService.sendWelcomeEmail((String) updated.get("email"));
        logInfo("Account verified for user: " + userId);
    }

    @Override
    public void resendVerificationEmail(VerifyEmailRequest req) {
        String email = req.getEmail().trim().toLowerCase();

        Map<String, Object> user = supabase.from("users")
                .select("id,is_verified,deleted_at")
                .eq("email", email)
                .maybeSingle();

        if (user == null) throw new UserNotFoundException();
        if (Boolean.TRUE.equals(user.get("is_verified"))) {
            throw new AppException(400, "email_already_verified", "Email is already verified");
        }

        Object canSend = supabase.rpc("can_send_email").execute(Map.of(
                "param_user_id",    String.valueOf(user.get("id")),
                "param_email_type", "verify_account_email",
                "param_email",      email
        ));
        if (!Boolean.TRUE.equals(canSend)) {
            throw new AppException(400, "email_limit_reached", "Email limit reached");
        }

        String token       = generateSecureToken();
        String hashedToken = HashUtil.sha256(token);
        supabase.rpc("insert_token").execute(Map.of(
                "param_user_id",    String.valueOf(user.get("id")),
                "param_token",      hashedToken,
                "param_token_type", "verify_account_email",
                "param_expires_at", OffsetDateTime.now().plusHours(1).toString()
        ));
        emailService.sendVerificationEmail(email, token);
    }

    @Override
    public User getUser(String userId) {
        Map<String, Object> row = supabase.from("users")
                .select("id,first_name,last_name,email,avatar,balance,is_verified,active_status,created_at")
                .eq("id", userId)
                .maybeSingle();
        if (row == null) throw new UserNotFoundException();
        return mapper.convertValue(row, User.class);
    }

    // ─── helpers ─────────────────────────────────────────────────────────────

    private String generateSecureToken() {
        byte[] bytes = new byte[20];
        new SecureRandom().nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }

    @SuppressWarnings("unchecked")
    private String extractUserIdFromTokenResult(Object result) {
        if (result instanceof List<?> list && !list.isEmpty()) {
            Map<String, Object> row = (Map<String, Object>) list.get(0);
            if (Boolean.TRUE.equals(row.get("success")) && row.get("user_id") != null) {
                return String.valueOf(row.get("user_id"));
            }
        }
        throw new InvalidTokenException();
    }

    private void setJwtCookie(HttpServletResponse response, String token) {
        Cookie cookie = new Cookie("jwt", token);
        cookie.setMaxAge(COOKIE_MAX_AGE);
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setSecure(isProduction);
        // SameSite via raw header because Jakarta Cookie API doesn't expose it
        response.addHeader("Set-Cookie",
                "jwt=" + token + "; Max-Age=" + COOKIE_MAX_AGE + "; Path=/; HttpOnly" +
                (isProduction ? "; Secure; SameSite=Strict" : "; SameSite=Lax"));
    }

    private void clearJwtCookie(HttpServletResponse response) {
        response.addHeader("Set-Cookie", "jwt=; Max-Age=0; Path=/; HttpOnly; SameSite=Lax");
    }

    private String extractJwtCookie(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) return null;
        for (Cookie c : cookies) {
            if ("jwt".equals(c.getName())) return c.getValue();
        }
        return null;
    }
}
