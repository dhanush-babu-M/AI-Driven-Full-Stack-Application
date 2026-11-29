package com.pathpilot.security;

import com.pathpilot.common.ApiErrorResponse;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.time.Instant;
import java.util.Map;

/**
 * Keeps the public DEMO account read-only by blocking mutating API requests while allowing reads and auth/logout.
 */
@Component
public class DemoReadOnlyFilter extends OncePerRequestFilter {

    private final ObjectMapper objectMapper;

    public DemoReadOnlyFilter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String method = request.getMethod();
        if (HttpMethod.GET.matches(method)
                || HttpMethod.HEAD.matches(method)
                || HttpMethod.OPTIONS.matches(method)) {
            return true;
        }
        String path = request.getRequestURI();
        if (path == null) {
            return true;
        }
        return "/api/auth/login".equals(path)
                || "/api/auth/register".equals(path)
                || "/api/auth/logout".equals(path);
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && isDemoAccount(auth)) {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            ApiErrorResponse body = new ApiErrorResponse(
                    Instant.now(),
                    HttpStatus.FORBIDDEN.value(),
                    "DEMO_READ_ONLY",
                    "Demo account is read-only. Register a free account to save your own changes.",
                    Map.of("demo", "true")
            );
            objectMapper.writeValue(response.getOutputStream(), body);
            return;
        }
        filterChain.doFilter(request, response);
    }

    private boolean isDemoAccount(Authentication auth) {
        if (auth.getPrincipal() instanceof AuthUserPrincipal principal
                && ("DEMO".equalsIgnoreCase(principal.role())
                || "demo@pathpilot.local".equalsIgnoreCase(principal.email()))) {
            return true;
        }
        return auth.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_DEMO".equalsIgnoreCase(authority.getAuthority()));
    }
}
