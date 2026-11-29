package com.minisearch.common;

import java.time.Instant;

// Data transfer object representing the health status response of the application.
public class HealthResponse {

    private String status;
    private String message;
    private Instant timestamp;

    public HealthResponse() {
    }

    public HealthResponse(String status, String message, Instant timestamp) {
        this.status = status;
        this.message = message;
        this.timestamp = timestamp;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }
}

