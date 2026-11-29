package com.minisearch.search;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Optional;
import java.util.Set;

// Component managing cached search responses in Redis with a 5-minute TTL and invalidation on indexing.
@Component
public class QueryCache {

    private static final Logger log = LoggerFactory.getLogger(QueryCache.class);
    private static final Duration CACHE_TTL = Duration.ofMinutes(5);
    private static final String KEY_PREFIX = "qcache:";

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public QueryCache(StringRedisTemplate redisTemplate, ObjectMapper objectMapper) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    public Optional<SearchResponse> get(String query, int page, int size) {
        String key = buildKey(query, page, size);
        String json = redisTemplate.opsForValue().get(key);
        if (json == null || json.isBlank()) {
            return Optional.empty();
        }

        try {
            SearchResponse response = objectMapper.readValue(json, SearchResponse.class);
            return Optional.of(response);
        } catch (JsonProcessingException e) {
            log.warn("Failed to deserialize cached search response for key {}: {}", key, e.getMessage());
            return Optional.empty();
        }
    }

    public void put(String query, int page, int size, SearchResponse response) {
        if (response == null) {
            return;
        }

        String key = buildKey(query, page, size);
        try {
            String json = objectMapper.writeValueAsString(response);
            redisTemplate.opsForValue().set(key, json, CACHE_TTL);
        } catch (JsonProcessingException e) {
            log.warn("Failed to serialize search response for caching: {}", e.getMessage());
        }
    }

    public void clear() {
        Set<String> keys = redisTemplate.keys(KEY_PREFIX + "*");
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
            log.info("Cleared {} cached search queries from Redis", keys.size());
        }
    }

    private String buildKey(String query, int page, int size) {
        String normalizedQuery = query != null ? query.trim().toLowerCase() : "";
        if (page == 0 && size == 10) {
            return KEY_PREFIX + normalizedQuery;
        }
        return KEY_PREFIX + normalizedQuery + ":" + page + ":" + size;
    }
}
