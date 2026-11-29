package com.minisearch.crawler;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

// Unit tests validating CrawlerTrapGuard limits against long URLs, excessive parameters, and domain page caps.
@ExtendWith(MockitoExtension.class)
class CrawlerTrapGuardTest {

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    private CrawlerTrapGuard crawlerTrapGuard;

    @BeforeEach
    void setUp() {
        crawlerTrapGuard = new CrawlerTrapGuard(redisTemplate);
    }

    @Test
    void isTooLong_ShouldDetectUrlsExceedingLimit() {
        String shortUrl = "https://example.com/page";
        String longUrl = "https://example.com/" + "x".repeat(500);

        assertFalse(crawlerTrapGuard.isTooLong(shortUrl));
        assertTrue(crawlerTrapGuard.isTooLong(longUrl));
    }

    @Test
    void hasExcessiveQueryParams_ShouldValidateQueryParameterCount() {
        assertFalse(crawlerTrapGuard.hasExcessiveQueryParams("https://example.com/"));
        assertFalse(crawlerTrapGuard.hasExcessiveQueryParams("https://example.com/search?q=test"));
        assertFalse(crawlerTrapGuard.hasExcessiveQueryParams("https://example.com/search?q=test&lang=en&page=1"));
        assertTrue(crawlerTrapGuard.hasExcessiveQueryParams("https://example.com/search?q=test&lang=en&page=1&sort=asc"));
    }

    @Test
    void isDomainCapExceeded_ShouldReturnTrueWhenCapReached() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("job:domain:pages:1:example.com")).thenReturn("50");

        assertTrue(crawlerTrapGuard.isDomainCapExceeded(1L, "example.com", 50));
    }

    @Test
    void isDomainCapExceeded_ShouldReturnFalseWhenUnderCapOrNull() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("job:domain:pages:1:example.com")).thenReturn("12");

        assertFalse(crawlerTrapGuard.isDomainCapExceeded(1L, "example.com", 50));
        assertFalse(crawlerTrapGuard.isDomainCapExceeded(null, "example.com"));
    }

    @Test
    void incrementDomainPageCount_ShouldIncrementAndSetTtl() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        crawlerTrapGuard.incrementDomainPageCount(1L, "example.com");

        verify(valueOperations).increment("job:domain:pages:1:example.com");
        verify(redisTemplate).expire(eq("job:domain:pages:1:example.com"), eq(24L), eq(TimeUnit.HOURS));
    }

    @Test
    void isSafeUrl_ShouldPassValidUrlAndFailOnViolations() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("job:domain:pages:1:example.com")).thenReturn("5");

        assertTrue(crawlerTrapGuard.isSafeUrl(1L, "https://example.com/good", "example.com"));

        // Too long
        assertFalse(crawlerTrapGuard.isSafeUrl(1L, "https://example.com/" + "a".repeat(501), "example.com"));

        // Too many query params
        assertFalse(crawlerTrapGuard.isSafeUrl(1L, "https://example.com/page?a=1&b=2&c=3&d=4", "example.com"));

        // Domain cap exceeded
        when(valueOperations.get("job:domain:pages:1:capped.com")).thenReturn("55");
        assertFalse(crawlerTrapGuard.isSafeUrl(1L, "https://capped.com/page", "capped.com"));
    }
}
