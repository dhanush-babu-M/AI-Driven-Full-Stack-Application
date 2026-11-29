package com.pathpilot.security;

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
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class DemoReadOnlyFilterTest {

    private final DemoReadOnlyFilter filter = new DemoReadOnlyFilter(new ObjectMapper());

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void blocksMutatingRequestsForDemoUser() throws Exception {
        setPrincipal(99L, "demo@pathpilot.local", "DEMO");

        MockHttpServletRequest request = new MockHttpServletRequest("DELETE", "/api/tasks/12");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        filter.doFilter(request, response, chain);

        assertEquals(403, response.getStatus());
        assertTrue(response.getContentAsString().contains("DEMO_READ_ONLY"));
        verify(chain, never()).doFilter(request, response);
    }

    @Test
    void allowsGetRequestsForDemoUser() throws Exception {
        setPrincipal(99L, "demo@pathpilot.local", "DEMO");

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/tasks");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        filter.doFilter(request, response, chain);

        assertEquals(200, response.getStatus());
        verify(chain).doFilter(request, response);
    }

    @Test
    void allowsLogoutAndNormalUserMutations() throws Exception {
        setPrincipal(99L, "demo@pathpilot.local", "DEMO");
        MockHttpServletRequest logoutReq = new MockHttpServletRequest("POST", "/api/auth/logout");
        MockHttpServletResponse logoutRes = new MockHttpServletResponse();
        FilterChain logoutChain = mock(FilterChain.class);
        filter.doFilter(logoutReq, logoutRes, logoutChain);
        verify(logoutChain).doFilter(logoutReq, logoutRes);

        setPrincipal(1L, "user@example.com", "USER");
        MockHttpServletRequest createReq = new MockHttpServletRequest("POST", "/api/tasks");
        MockHttpServletResponse createRes = new MockHttpServletResponse();
        FilterChain createChain = mock(FilterChain.class);
        filter.doFilter(createReq, createRes, createChain);
        verify(createChain).doFilter(createReq, createRes);
    }

    private void setPrincipal(Long id, String email, String role) {
        AuthUserPrincipal principal = new AuthUserPrincipal(id, email, role);
        var auth = new UsernamePasswordAuthenticationToken(
                principal,
                null,
                List.of(new SimpleGrantedAuthority("ROLE_" + role))
        );
        SecurityContextHolder.getContext().setAuthentication(auth);
    }
}
