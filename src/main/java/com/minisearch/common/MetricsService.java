package com.minisearch.common;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Service;

// Service managing custom Micrometer application metrics exposed via Prometheus.
@Service
public class MetricsService {

    private final Counter pagesCrawledCounter;
    private final Counter pagesIndexedCounter;
    private final Counter searchesCounter;
    private final Counter cacheHitsCounter;
    private final Counter failuresCounter;

    public MetricsService(MeterRegistry meterRegistry) {
        this.pagesCrawledCounter = Counter.builder("minisearch.pages.crawled")
                .description("Total number of web pages successfully crawled")
                .register(meterRegistry);

        this.pagesIndexedCounter = Counter.builder("minisearch.pages.indexed")
                .description("Total number of web pages inverted and indexed")
                .register(meterRegistry);

        this.searchesCounter = Counter.builder("minisearch.searches")
                .description("Total number of search queries executed")
                .register(meterRegistry);

        this.cacheHitsCounter = Counter.builder("minisearch.cache.hits")
                .description("Total number of search queries served directly from Redis cache")
                .register(meterRegistry);

        this.failuresCounter = Counter.builder("minisearch.failures")
                .description("Total number of pipeline or network processing failures")
                .register(meterRegistry);
    }

    public void incrementPagesCrawled() {
        pagesCrawledCounter.increment();
    }

    public void incrementPagesIndexed() {
        pagesIndexedCounter.increment();
    }

    public void incrementSearches() {
        searchesCounter.increment();
    }

    public void incrementCacheHits() {
        cacheHitsCounter.increment();
    }

    public void incrementFailures() {
        failuresCounter.increment();
    }

    public double getPagesCrawledCount() {
        return pagesCrawledCounter.count();
    }

    public double getPagesIndexedCount() {
        return pagesIndexedCounter.count();
    }

    public double getSearchesCount() {
        return searchesCounter.count();
    }

    public double getCacheHitsCount() {
        return cacheHitsCounter.count();
    }

    public double getFailuresCount() {
        return failuresCounter.count();
    }
}
