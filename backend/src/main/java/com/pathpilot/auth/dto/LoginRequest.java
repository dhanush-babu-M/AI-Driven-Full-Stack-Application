package com.pathpilot.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "Email or phone is required.")
        String identifier,

        @NotBlank(message = "Password is required.")
        String password,

        Boolean rememberMe
) {
    public LoginRequest(String identifier, String password) {
        this(identifier, password, false);
    }

    @Override
    public String toString() {
        return "LoginRequest[identifier=" + identifier + ", rememberMe=" + Boolean.TRUE.equals(rememberMe) + ", password=[REDACTED]]";
    }
}
