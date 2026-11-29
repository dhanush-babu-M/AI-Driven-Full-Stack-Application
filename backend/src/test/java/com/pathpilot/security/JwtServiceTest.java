package com.pathpilot.security;

import com.pathpilot.config.AppProperties;
import com.pathpilot.user.User;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceTest {

    private AppProperties props(String secret, long expMinutes) {
        return new AppProperties(
                "PathPilot",
                "Track . Learn . Grow",
                new AppProperties.CorsProperties(List.of("http://localhost:5173")),
                new AppProperties.JwtProperties(secret, expMinutes, "pathpilot_token", false, "Lax"),
                new AppProperties.RateLimitProperties(5, 60),
                null, null, null
        );
    }

    @Test
    void shortSecret_throwsAtStartup() {
        assertThrows(IllegalStateException.class,
                () -> new JwtService(props("too-short", 30), new ObjectMapper()));
    }

    @Test
    void generateAndValidate_rejectsTamperedAndMalformedTokens() {
        JwtService jwtService = new JwtService(
                props("this-is-a-strong-32-plus-byte-test-secret", 30),
                new ObjectMapper()
        );

        User user = new User();
        user.setId(42L);
        user.setEmail("dev@pathpilot.local");
        user.setRole("USER");

        String token = jwtService.generateToken(user);
        Optional<AuthUserPrincipal> parsed = jwtService.parseAndValidate(token);
        assertTrue(parsed.isPresent());
        assertEquals(42L, parsed.get().userId());
        assertEquals("dev@pathpilot.local", parsed.get().email());

        // Tampering with signature must fail validation
        String tampered = token.substring(0, token.length() - 2) + "xx";
        assertTrue(jwtService.parseAndValidate(tampered).isEmpty());
        assertTrue(jwtService.parseAndValidate("not-a-jwt").isEmpty());
        assertTrue(jwtService.parseAndValidate("").isEmpty());
    }
}
