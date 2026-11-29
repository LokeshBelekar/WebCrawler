package com.minisearch.search;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Unit tests validating Redis query caching, 5-minute TTL setting, and cache invalidation.
@ExtendWith(MockitoExtension.class)
class QueryCacheTest {

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    private ObjectMapper objectMapper;
    private QueryCache queryCache;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        queryCache = new QueryCache(redisTemplate, objectMapper);
    }

    @Test
    void putAndGet_ShouldSerializeAndRetrieveCachedResponse() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        SearchResultItem item = new SearchResultItem(1L, "https://example.com", "Title", "Snippet", 2.5);
        SearchResponse response = new SearchResponse("search", 0, 10, 1, List.of(item));

        queryCache.put("search", 0, 10, response);

        verify(valueOperations).set(eq("qcache:search"), org.mockito.ArgumentMatchers.anyString(), eq(Duration.ofMinutes(5)));

        when(valueOperations.get("qcache:search")).thenReturn("{\"query\":\"search\",\"page\":0,\"size\":10,\"totalHits\":1,\"results\":[{\"pageId\":1,\"url\":\"https://example.com\",\"title\":\"Title\",\"snippet\":\"Snippet\",\"score\":2.5}]}");

        Optional<SearchResponse> cached = queryCache.get("search", 0, 10);
        assertTrue(cached.isPresent());
        assertEquals("search", cached.get().getQuery());
        assertEquals(1, cached.get().getTotalHits());
        assertEquals("Snippet", cached.get().getResults().get(0).getSnippet());
    }

    @Test
    void clear_ShouldDeleteAllQueryCacheKeys() {
        when(redisTemplate.keys("qcache:*")).thenReturn(Set.of("qcache:search", "qcache:crawler"));

        queryCache.clear();

        verify(redisTemplate).delete(Set.of("qcache:search", "qcache:crawler"));
    }
}
