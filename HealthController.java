package com.tradeapi.controller;

import com.tradeapi.util.SessionStore;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@Tag(name = "Health", description = "Service status")
public class HealthController {

    private final SessionStore sessionStore;

    @GetMapping("/")
    @Operation(summary = "API info")
    public Map<String, Object> root() {
        return Map.of(
                "service", "Trade Opportunities API",
                "status", "running",
                "version", "1.0.0",
                "docs", "/docs"
        );
    }

    @GetMapping("/health")
    @Operation(summary = "Health check")
    public Map<String, Object> health() {
        return Map.of(
                "status", "healthy",
                "timestamp", Instant.now().toString(),
                "active_sessions", sessionStore.getActiveSessionCount()
        );
    }
}
