package com.minisearch.crawler;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

// Service managing the distributed visited URL set for crawl jobs using Redis SADD.
@Service
public class VisitedService {

    private final StringRedisTemplate redisTemplate;

    public VisitedService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public boolean markIfUnvisited(Long jobId, String url) {
        String key = buildVisitedKey(jobId);
        Long addedCount = redisTemplate.opsForSet().add(key, url);
        return addedCount != null && addedCount > 0;
    }

    public boolean isVisited(Long jobId, String url) {
        String key = buildVisitedKey(jobId);
        Boolean member = redisTemplate.opsForSet().isMember(key, url);
        return Boolean.TRUE.equals(member);
    }

    public Long getVisitedCount(Long jobId) {
        String key = buildVisitedKey(jobId);
        return redisTemplate.opsForSet().size(key);
    }

    private String buildVisitedKey(Long jobId) {
        return "visited:" + jobId;
    }
}

