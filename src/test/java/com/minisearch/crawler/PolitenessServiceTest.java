package com.minisearch.crawler;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Unit tests validating domain extraction, politeness lock checks, and TTL settings.
@ExtendWith(MockitoExtension.class)
class PolitenessServiceTest {

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    private PolitenessService politenessService;

    @BeforeEach
    void setUp() {
        politenessService = new PolitenessService(redisTemplate);
    }

    @Test
    void extractDomain_ShouldExtractHostInLowercase() {
        assertEquals("example.com", politenessService.extractDomain("https://EXAMPLE.COM/path"));
        assertEquals("sub.domain.org", politenessService.extractDomain("http://sub.Domain.org:8080/test"));
        assertEquals("", politenessService.extractDomain("invalid-url"));
        assertEquals("", politenessService.extractDomain(null));
    }

    @Test
    void isPolitenessLocked_ShouldReturnTrueIfKeyExists() {
        when(redisTemplate.hasKey("domain:last:example.com")).thenReturn(true);
        when(redisTemplate.hasKey("domain:last:other.com")).thenReturn(false);

        assertTrue(politenessService.isPolitenessLocked("example.com"));
        assertFalse(politenessService.isPolitenessLocked("other.com"));
    }

    @Test
    void applyLock_ShouldSetKeyWithTwoSecondTtl() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        politenessService.applyLock("example.com");

        verify(valueOperations).set("domain:last:example.com", "1", Duration.ofSeconds(2));
    }
}

