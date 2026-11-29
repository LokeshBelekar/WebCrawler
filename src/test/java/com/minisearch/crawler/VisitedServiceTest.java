package com.minisearch.crawler;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.SetOperations;
import org.springframework.data.redis.core.StringRedisTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Unit tests validating Redis SADD-based deduplication in VisitedService.
@ExtendWith(MockitoExtension.class)
class VisitedServiceTest {

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private SetOperations<String, String> setOperations;

    private VisitedService visitedService;

    @BeforeEach
    void setUp() {
        visitedService = new VisitedService(redisTemplate);
        when(redisTemplate.opsForSet()).thenReturn(setOperations);
    }

    @Test
    void markIfUnvisited_WhenUrlIsNew_ShouldReturnTrue() {
        when(setOperations.add("visited:1", "https://example.com")).thenReturn(1L);

        boolean result = visitedService.markIfUnvisited(1L, "https://example.com");

        assertTrue(result);
        verify(setOperations).add("visited:1", "https://example.com");
    }

    @Test
    void markIfUnvisited_WhenUrlAlreadyVisited_ShouldReturnFalse() {
        when(setOperations.add("visited:1", "https://example.com")).thenReturn(0L);

        boolean result = visitedService.markIfUnvisited(1L, "https://example.com");

        assertFalse(result);
    }

    @Test
    void isVisited_ShouldReflectSetMembership() {
        when(setOperations.isMember("visited:1", "https://example.com")).thenReturn(true);
        when(setOperations.isMember("visited:1", "https://example.com/other")).thenReturn(false);

        assertTrue(visitedService.isVisited(1L, "https://example.com"));
        assertFalse(visitedService.isVisited(1L, "https://example.com/other"));
    }
}

