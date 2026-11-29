package com.minisearch.search;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Unit tests validating Redis sorted-set-based autocomplete suggestions by prefix and document frequency.
@ExtendWith(MockitoExtension.class)
class SuggestServiceTest {

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ZSetOperations<String, String> zSetOperations;

    private SuggestService suggestService;

    @BeforeEach
    void setUp() {
        suggestService = new SuggestService(redisTemplate);
    }

    @Test
    void recordTerm_ShouldIncrementScoreInSortedSet() {
        when(redisTemplate.opsForZSet()).thenReturn(zSetOperations);

        suggestService.recordTerm("search");

        verify(zSetOperations).incrementScore(SuggestService.SUGGEST_KEY, "search", 1.0);
    }

    @Test
    void suggest_ShouldFilterPrefixAndLimitToTopFiveResults() {
        when(redisTemplate.opsForZSet()).thenReturn(zSetOperations);

        // Pre-sorted by score descending in Redis
        Set<String> terms = new LinkedHashSet<>(List.of(
                "search", "searching", "server", "security", "sea", "season", "crawler"
        ));
        when(zSetOperations.reverseRange(SuggestService.SUGGEST_KEY, 0, 1000)).thenReturn(terms);

        List<String> suggestions = suggestService.suggest("se");

        // Top 5 terms starting with "se"
        assertEquals(List.of("search", "searching", "server", "security", "sea"), suggestions);
    }
}
