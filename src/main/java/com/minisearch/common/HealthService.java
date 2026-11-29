package com.minisearch.common;

import org.springframework.stereotype.Service;

import java.time.Instant;

// Service that provides application health status details.
@Service
public class HealthService {

    public HealthResponse getHealth() {
        return new HealthResponse("UP", "MiniSearch is running smoothly", Instant.now());
    }
}

