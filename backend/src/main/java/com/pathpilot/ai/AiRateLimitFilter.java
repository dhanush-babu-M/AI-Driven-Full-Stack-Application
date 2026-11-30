package com.pathpilot.ai;

import com.pathpilot.common.ApiErrorResponse;
import com.pathpilot.common.SlidingWindowRateLimiter;
import com.pathpilot.config.AppProperties;
import com.pathpilot.security.AuthUserPrincipal;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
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
 * Per-user sliding-window rate limiter protecting /api/ai/** endpoints.
 */
@Component
public class AiRateLimitFilter extends OncePerRequestFilter {

    private final ObjectMapper objectMapper;
    private final SlidingWindowRateLimiter limiter;

    public AiRateLimitFilter(AppProperties appProperties, ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        this.limiter = new SlidingWindowRateLimiter(
                appProperties.ai().rateLimitMax(),
                appProperties.ai().rateLimitWindowSeconds()
        );
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        if (path == null) {
            return true;
        }
        if (path.startsWith("/api/reports/") && path.endsWith("/regenerate")
                && "POST".equalsIgnoreCase(request.getMethod())) {
            return false;
        }
        if (!path.startsWith("/api/ai/")) {
            return true;
        }
        // Only rate-limit generation/agent endpoints; allow reading/reviewing proposals freely.
        return path.startsWith("/api/ai/proposals");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth.getPrincipal() == null) {
            filterChain.doFilter(request, response);
            return;
        }

        String userKey = (auth.getPrincipal() instanceof AuthUserPrincipal principal)
                ? "user:" + principal.userId()
                : String.valueOf(auth.getPrincipal());
        SlidingWindowRateLimiter.Decision decision = limiter.tryAcquire(userKey);

        if (!decision.allowed()) {
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setHeader("Retry-After", String.valueOf(decision.retryAfterSeconds()));
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            ApiErrorResponse error = new ApiErrorResponse(
                    Instant.now(),
                    HttpStatus.TOO_MANY_REQUESTS.value(),
                    "AI_RATE_LIMIT_EXCEEDED",
                    "You have reached the AI request rate limit. Please wait a moment and try again.",
                    Map.of()
            );
            objectMapper.writeValue(response.getOutputStream(), error);
            return;
        }

        filterChain.doFilter(request, response);
    }

    public void clearAll() {
        limiter.clearAll();
    }
}
