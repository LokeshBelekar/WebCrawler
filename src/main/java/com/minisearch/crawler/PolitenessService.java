package com.minisearch.crawler;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.time.Duration;

// Service enforcing politeness delays by maintaining a short-lived Redis lock key per domain.
@Service
public class PolitenessService {

    private static final Duration POLITENESS_DELAY = Duration.ofSeconds(2);
    private static final String KEY_PREFIX = "domain:last:";

    private final StringRedisTemplate redisTemplate;

    public PolitenessService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public boolean isPolitenessLocked(String domain) {
        if (domain == null || domain.isBlank()) {
            return false;
        }
        return Boolean.TRUE.equals(redisTemplate.hasKey(buildKey(domain)));
    }

    public boolean acquireLock(String domain) {
        if (domain == null || domain.isBlank()) {
            return true;
        }
        Boolean acquired = redisTemplate.opsForValue().setIfAbsent(buildKey(domain), "1", POLITENESS_DELAY);
        return Boolean.TRUE.equals(acquired);
    }

    public void applyLock(String domain) {
        if (domain != null && !domain.isBlank()) {
            redisTemplate.opsForValue().set(buildKey(domain), "1", POLITENESS_DELAY);
        }
    }

    public String extractDomain(String rawUrl) {
        if (rawUrl == null || rawUrl.isBlank()) {
            return "";
        }
        try {
            URI uri = URI.create(rawUrl);
            String host = uri.getHost();
            return host != null ? host.toLowerCase() : "";
        } catch (Exception e) {
            return "";
        }
    }

    private String buildKey(String domain) {
        return KEY_PREFIX + domain.toLowerCase();
    }
}

