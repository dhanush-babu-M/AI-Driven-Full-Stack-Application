package com.pathpilot.common;

import com.pathpilot.config.AppProperties;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
@RequestMapping("/api/health")
@Tag(name = "Health", description = "Public liveness check for PathPilot backend")
public class HealthController {

    private final AppProperties appProperties;
    private final Environment environment;

    public HealthController(AppProperties appProperties, Environment environment) {
        this.appProperties = appProperties;
        this.environment = environment;
    }

    @GetMapping
    @Operation(summary = "Check API health", description = "Returns application UP status, configured name, UTC timestamp, and whether the public demo profile is active.")
    public HealthResponse health() {
        boolean demoEnabled = environment.acceptsProfiles(Profiles.of("demo"));
        return new HealthResponse("UP", appProperties.name(), Instant.now(), demoEnabled);
    }

    public record HealthResponse(String status, String appName, Instant time, boolean demoEnabled) {
    }
}
