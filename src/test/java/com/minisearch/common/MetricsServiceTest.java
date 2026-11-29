package com.minisearch.common;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Unit tests validating that MetricsService updates internal Micrometer counters correctly.
class MetricsServiceTest {

    private MetricsService metricsService;

    @BeforeEach
    void setUp() {
        SimpleMeterRegistry registry = new SimpleMeterRegistry();
        metricsService = new MetricsService(registry);
    }

    @Test
    void incrementMethods_ShouldIncreaseCorrespondingCounterValues() {
        assertEquals(0.0, metricsService.getPagesCrawledCount());
        metricsService.incrementPagesCrawled();
        assertEquals(1.0, metricsService.getPagesCrawledCount());

        assertEquals(0.0, metricsService.getPagesIndexedCount());
        metricsService.incrementPagesIndexed();
        assertEquals(1.0, metricsService.getPagesIndexedCount());

        assertEquals(0.0, metricsService.getSearchesCount());
        metricsService.incrementSearches();
        assertEquals(1.0, metricsService.getSearchesCount());

        assertEquals(0.0, metricsService.getCacheHitsCount());
        metricsService.incrementCacheHits();
        assertEquals(1.0, metricsService.getCacheHitsCount());

        assertEquals(0.0, metricsService.getFailuresCount());
        metricsService.incrementFailures();
        assertEquals(1.0, metricsService.getFailuresCount());
    }
}
