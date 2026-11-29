package com.minisearch.crawler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.util.concurrent.TimeUnit;

// Component that defends against crawler traps by enforcing maximum URL lengths, query parameter limits, and per-domain page caps.
@Component
public class CrawlerTrapGuard {

    private static final Logger log = LoggerFactory.getLogger(CrawlerTrapGuard.class);

    public static final int MAX_URL_LENGTH = 500;
    public static final int MAX_QUERY_PARAMS = 3;
    public static final int DEFAULT_MAX_PAGES_PER_DOMAIN = 50;

    private static final String DOMAIN_PAGE_COUNT_PREFIX = "job:domain:pages:";
    private static final long CACHE_TTL_HOURS = 24;

    private final StringRedisTemplate redisTemplate;

    public CrawlerTrapGuard(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public boolean isTooLong(String url) {
        return url != null && url.length() > MAX_URL_LENGTH;
    }

    public boolean hasExcessiveQueryParams(String url) {
        if (url == null || !url.contains("?")) {
            return false;
        }
        try {
            URI uri = URI.create(url);
            String rawQuery = uri.getRawQuery();
            if (rawQuery == null || rawQuery.isBlank()) {
                return false;
            }
            return countQueryParams(rawQuery) > MAX_QUERY_PARAMS;
        } catch (Exception e) {
            int qIndex = url.indexOf('?');
            String query = url.substring(qIndex + 1);
            int hashIndex = query.indexOf('#');
            if (hashIndex != -1) {
                query = query.substring(0, hashIndex);
            }
            return countQueryParams(query) > MAX_QUERY_PARAMS;
        }
    }

    public int countQueryParams(String queryString) {
        if (queryString == null || queryString.isBlank()) {
            return 0;
        }
        String[] pairs = queryString.split("&");
        int count = 0;
        for (String pair : pairs) {
            if (!pair.isBlank()) {
                count++;
            }
        }
        return count;
    }

    public boolean isDomainCapExceeded(Long jobId, String domain) {
        return isDomainCapExceeded(jobId, domain, DEFAULT_MAX_PAGES_PER_DOMAIN);
    }

    public boolean isDomainCapExceeded(Long jobId, String domain, int maxPagesPerDomain) {
        if (jobId == null || domain == null || domain.isBlank()) {
            return false;
        }
        String key = DOMAIN_PAGE_COUNT_PREFIX + jobId + ":" + domain;
        String countStr = redisTemplate.opsForValue().get(key);
        if (countStr != null) {
            try {
                int currentCount = Integer.parseInt(countStr);
                return currentCount >= maxPagesPerDomain;
            } catch (NumberFormatException ignored) {
            }
        }
        return false;
    }

    public void incrementDomainPageCount(Long jobId, String domain) {
        if (jobId == null || domain == null || domain.isBlank()) {
            return;
        }
        String key = DOMAIN_PAGE_COUNT_PREFIX + jobId + ":" + domain;
        redisTemplate.opsForValue().increment(key);
        redisTemplate.expire(key, CACHE_TTL_HOURS, TimeUnit.HOURS);
    }

    public boolean isSafeUrl(Long jobId, String url, String domain) {
        if (isTooLong(url)) {
            log.info("Skipping URL exceeding max length ({} chars): {}", MAX_URL_LENGTH, url);
            return false;
        }
        if (hasExcessiveQueryParams(url)) {
            log.info("Skipping URL with > {} query parameters: {}", MAX_QUERY_PARAMS, url);
            return false;
        }
        if (isDomainCapExceeded(jobId, domain)) {
            log.info("Domain {} exceeded cap of {} pages for job {}, skipping {}",
                    domain, DEFAULT_MAX_PAGES_PER_DOMAIN, jobId, url);
            return false;
        }
        return true;
    }
}
