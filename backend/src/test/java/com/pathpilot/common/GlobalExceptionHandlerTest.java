package com.pathpilot.common;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;

import java.time.format.DateTimeParseException;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void errorResponses_useConsistentShapeWithoutStackTraces() {
        ResponseEntity<ApiErrorResponse> apiEx = handler.handleApiException(
                new ApiException(HttpStatus.NOT_FOUND, "TASK_NOT_FOUND", "Task not found.", Map.of("id", "Missing"))
        );
        assertEquals(404, apiEx.getStatusCode().value());
        assertEquals("TASK_NOT_FOUND", apiEx.getBody().code());
        assertEquals("Missing", apiEx.getBody().fieldErrors().get("id"));
        assertNotNull(apiEx.getBody().timestamp());

        ResponseEntity<ApiErrorResponse> generic = handler.handleGeneric(
                new RuntimeException("NullPointer at com.pathpilot.secret.InternalLine:99")
        );
        assertEquals(500, generic.getStatusCode().value());
        assertEquals("INTERNAL_ERROR", generic.getBody().code());
        assertFalse(generic.getBody().message().contains("NullPointer"));
        assertFalse(generic.getBody().message().contains("InternalLine"));

        ResponseEntity<ApiErrorResponse> methodNotAllowed = handler.handleMethodNotAllowed(
                new HttpRequestMethodNotSupportedException("DELETE")
        );
        assertEquals(405, methodNotAllowed.getStatusCode().value());

        ResponseEntity<ApiErrorResponse> missingParam = handler.handleMissingParam(
                new MissingServletRequestParameterException("scope", "String")
        );
        assertEquals(400, missingParam.getStatusCode().value());
        assertEquals("MISSING_PARAMETER", missingParam.getBody().code());

        ResponseEntity<ApiErrorResponse> dateErr = handler.handleDateTimeParse(
                new DateTimeParseException("bad", "2026-99", 5)
        );
        assertEquals(400, dateErr.getStatusCode().value());

        ResponseEntity<ApiErrorResponse> denied = handler.handleAccessDenied(new AccessDeniedException("Denied"));
        assertEquals(403, denied.getStatusCode().value());
    }
}
