package com.app.backend.filter;

import com.app.backend.supabase.SupabaseClient;
import com.app.backend.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Reads the "jwt" HTTP-only cookie, validates the token, loads the user from Supabase,
 * and places them in the Spring Security context — same logic as the Node.js protectRoute middleware.
 */
@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final SupabaseClient supabase;

    public JwtAuthFilter(JwtUtil jwtUtil, SupabaseClient supabase) {
        this.jwtUtil   = jwtUtil;
        this.supabase  = supabase;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String token = extractJwt(request);

        if (token != null && jwtUtil.isValid(token)) {
            String userId = jwtUtil.extractUserId(token);
            if (userId != null) {
                try {
                    Map<String, Object> user = supabase.from("users")
                            .select("id,first_name,last_name,balance,email,avatar,is_verified,active_status,created_at,deleted_at")
                            .eq("id", userId)
                            .maybeSingle();

                    if (user != null
                            && Boolean.TRUE.equals(user.get("is_verified"))
                            && user.get("deleted_at") == null) {

                        UserDetails principal = User.withUsername(userId)
                                .password("") .authorities(List.of()).build();

                        UsernamePasswordAuthenticationToken auth =
                                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
                        auth.setDetails(user); // carry the full user map for controllers
                        SecurityContextHolder.getContext().setAuthentication(auth);
                    }
                } catch (Exception ignored) {
                    // token valid but user lookup failed — treat as unauthenticated
                }
            }
        }

        chain.doFilter(request, response);
    }

    private String extractJwt(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) return null;
        for (Cookie c : cookies) {
            if ("jwt".equals(c.getName())) return c.getValue();
        }
        return null;
    }
}
