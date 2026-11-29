package com.pathpilot.security;

import com.pathpilot.ai.AiRateLimitFilter;
import com.pathpilot.config.AppProperties;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

class RateLimitFilterTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void authRateLimitBlocksExcessiveLoginAttemptsPerIp() throws Exception {
        AppProperties props = new AppProperties(
                "PathPilot",
                "Tagline",
                new AppProperties.CorsProperties(List.of("http://localhost:5173")),
                new AppProperties.JwtProperties("test-secret-with-at-least-32-characters-long", 30, "pathpilot_token", false, "Lax"),
                new AppProperties.RateLimitProperties(2, 60),
                null,
                null,
                null
        );
        AuthRateLimitFilter filter = new AuthRateLimitFilter(props, objectMapper);
        FilterChain chain = mock(FilterChain.class);

        for (int i = 0; i < 2; i++) {
            MockHttpServletRequest req = new MockHttpServletRequest("POST", "/api/auth/login");
            req.setRemoteAddr("203.0.113.10");
            MockHttpServletResponse res = new MockHttpServletResponse();
            filter.doFilter(req, res, chain);
            assertEquals(200, res.getStatus());
        }

        MockHttpServletRequest blockedReq = new MockHttpServletRequest("POST", "/api/auth/login");
        blockedReq.setRemoteAddr("203.0.113.10");
        MockHttpServletResponse blockedRes = new MockHttpServletResponse();
        filter.doFilter(blockedReq, blockedRes, chain);

        assertEquals(429, blockedRes.getStatus());
        assertNotNull(blockedRes.getHeader("Retry-After"));
        assertTrue(blockedRes.getContentAsString().contains("RATE_LIMIT_EXCEEDED"));
        verify(chain, times(2)).doFilter(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
    }

    @Test
    void aiRateLimitBlocksExcessiveAgentCallsWhileSkippingProposalInboxReads() throws Exception {
        AppProperties props = new AppProperties(
                "PathPilot",
                "Tagline",
                new AppProperties.CorsProperties(List.of("http://localhost:5173")),
                new AppProperties.JwtProperties("test-secret-with-at-least-32-characters-long", 30, "pathpilot_token", false, "Lax"),
                new AppProperties.RateLimitProperties(10, 60),
                null,
                null,
                new AppProperties.AiProperties("gemini", "", "gemini-3.5-flash-lite", "https://example.com", 5000, 1, 2, 60)
        );
        AiRateLimitFilter filter = new AiRateLimitFilter(props, objectMapper);
        FilterChain chain = mock(FilterChain.class);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        new AuthUserPrincipal(77L, "user@test.local", "USER"),
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_USER"))
                )
        );

        for (int i = 0; i < 2; i++) {
            MockHttpServletRequest req = new MockHttpServletRequest("POST", "/api/ai/agent");
            MockHttpServletResponse res = new MockHttpServletResponse();
            filter.doFilter(req, res, chain);
            assertEquals(200, res.getStatus());
        }

        MockHttpServletRequest blockedReq = new MockHttpServletRequest("POST", "/api/ai/agent");
        MockHttpServletResponse blockedRes = new MockHttpServletResponse();
        filter.doFilter(blockedReq, blockedRes, chain);

        assertEquals(429, blockedRes.getStatus());
        assertNotNull(blockedRes.getHeader("Retry-After"));
        assertTrue(blockedRes.getContentAsString().contains("AI_RATE_LIMIT_EXCEEDED"));

        // Reading proposal inbox must remain unthrottled
        MockHttpServletRequest proposalsReq = new MockHttpServletRequest("GET", "/api/ai/proposals");
        MockHttpServletResponse proposalsRes = new MockHttpServletResponse();
        filter.doFilter(proposalsReq, proposalsRes, chain);
        assertEquals(200, proposalsRes.getStatus());
        verify(chain, times(3)).doFilter(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
    }
}
