package com.project.linkedIn.api_gateway.filters;

import com.project.linkedIn.api_gateway.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;

@Component
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    private static final List<String> PUBLIC_ENDPOINTS = List.of(
            "/api/v1/users/auth/**",
            "/api/v1/auth/**",
            "/users/auth/**",
            "/auth/**"
    );

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();
        log.info("🔑 JWT FILTER RUNNING! Path: {}", path);

        if (isPublicEndpoint(path)) {
            log.info("🌐 Public endpoint - bypassing JWT: {}", path);
            filterChain.doFilter(request, response);
            return;
        }

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.warn("🚫 No token provided for protected endpoint: {}", path);
            sendError(response, HttpStatus.UNAUTHORIZED, "JWT token required");
            return;
        }

        try {
            String jwtToken = authHeader.substring(7);
            Long userId = jwtService.getUserIdFromToken(jwtToken);

            if (userId != null) {
                // ✅ FIXED: Proper HttpServletRequestWrapper
                HttpServletRequest wrappedRequest = new HttpServletRequestWrapper(request) {
                    @Override
                    public String getHeader(String name) {
                        if ("X-User-Id".equalsIgnoreCase(name)) {
                            return userId.toString();
                        }
                        return super.getHeader(name);
                    }

                    @Override
                    public Enumeration<String> getHeaders(String name) {
                        if ("X-User-Id".equalsIgnoreCase(name)) {
                            return Collections.enumeration(List.of(userId.toString()));
                        }
                        return super.getHeaders(name);
                    }

                    @Override
                    public Enumeration<String> getHeaderNames() {
                        Enumeration<String> headers = super.getHeaderNames();
                        List<String> headerNames = Collections.list(headers);
                        if (!headerNames.stream().anyMatch(n -> "X-User-Id".equalsIgnoreCase(n))) {
                            headerNames.add("X-User-Id");
                        }
                        return Collections.enumeration(headerNames);
                    }
                };

                log.info("✅ User authenticated: {} - Forwarding with X-User-Id header", userId);
                filterChain.doFilter(wrappedRequest, response);

            } else {
                log.warn("🚫 Invalid token for: {}", path);
                sendError(response, HttpStatus.UNAUTHORIZED, "Invalid JWT token");
            }
        } catch (Exception e) {
            log.error("❌ JWT validation failed: {}", e.getMessage(), e);
            sendError(response, HttpStatus.UNAUTHORIZED, "Token validation failed");
        }
    }

    private void sendError(HttpServletResponse response, HttpStatus status, String message) throws IOException {
        response.setStatus(status.value());
        response.getWriter().write("{\"error\": \"" + message + "\"}");
        response.setContentType("application/json");
    }

    private boolean isPublicEndpoint(String path) {
        return PUBLIC_ENDPOINTS.stream().anyMatch(publicPath -> {
            if (publicPath.contains("**")) {
                return path.startsWith(publicPath.replace("**", ""));
            }
            return path.equals(publicPath);
        });
    }
}
