package com.pathpilot.common;

import com.pathpilot.config.AppProperties;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
@RequestMapping("/api/health")
@Tag(name = "Health", description = "Public liveness check for PathPilot backend")
public class HealthController {

    private final AppProperties appProperties;

    public HealthController(AppProperties appProperties) {
        this.appProperties = appProperties;
    }

    @GetMapping
    @Operation(summary = "Check API health", description = "Returns application UP status, configured name, and UTC timestamp.")
    public HealthResponse health() {
        return new HealthResponse("UP", appProperties.name(), Instant.now());
    }

    public record HealthResponse(String status, String appName, Instant time) {
    }
}
