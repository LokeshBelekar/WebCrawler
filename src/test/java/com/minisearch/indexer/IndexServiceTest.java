package com.minisearch.indexer;

import com.minisearch.common.MetricsService;
import com.minisearch.search.QueryCache;
import com.minisearch.search.SuggestService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

// Unit tests validating inverted index creation, idempotent statistics accounting, and cache invalidation.
@ExtendWith(MockitoExtension.class)
class IndexServiceTest {

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @Mock
    private HashOperations<String, Object, Object> hashOperations;

    @Mock
    private QueryCache queryCache;

    @Mock
    private SuggestService suggestService;

    @Mock
    private MetricsService metricsService;

    private Tokenizer tokenizer;
    private StopWords stopWords;
    private Stemmer stemmer;
    private IndexService indexService;

    @BeforeEach
    void setUp() {
        tokenizer = new Tokenizer();
        stopWords = new StopWords();
        stemmer = new Stemmer();
        indexService = new IndexService(tokenizer, stopWords, stemmer, redisTemplate, queryCache, suggestService, metricsService);
    }

    @Test
    void computeTermFrequencies_ShouldFilterStopWordsAndStemTerms() {
        String text = "The quick brown fox is jumping over the lazy foxes";
        var tokens = tokenizer.tokenize(text);
        Map<String, Integer> tf = indexService.computeTermFrequencies(tokens);

        assertEquals(1, tf.get("quick"));
        assertEquals(1, tf.get("brown"));
        assertEquals(2, tf.get("fox"));   // "fox" and stemmed "foxes"
        assertEquals(1, tf.get("jump"));  // stemmed "jumping"
        assertEquals(1, tf.get("lazy"));
        // Stop words "the", "is", "over" must be absent
        assertEquals(null, tf.get("the"));
        assertEquals(null, tf.get("is"));
    }

    @Test
    void indexPage_NewDocument_ShouldWriteInvertedIndexAndIncrementStatsAndClearCache() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(redisTemplate.opsForHash()).thenReturn(hashOperations);
        when(valueOperations.get("doclen:10")).thenReturn(null);

        indexService.indexPage(10L, "Fast search engines and fast crawlers");

        // Total raw tokens = 6 ("fast", "search", "engines", "and", "fast", "crawlers")
        verify(valueOperations).increment("stats:docCount", 1);
        verify(valueOperations).increment("stats:totalLength", 6);
        verify(valueOperations).set("doclen:10", "6");

        // Verify inverted index hashes for terms
        verify(hashOperations).put("idx:fast", "10", "2");
        verify(hashOperations).put("idx:search", "10", "1");
        verify(hashOperations).put("idx:engine", "10", "1");
        verify(hashOperations).put("idx:crawler", "10", "1");

        // Verify autocomplete terms recorded
        verify(suggestService).recordTerm("fast");
        verify(suggestService).recordTerm("search");
        verify(suggestService).recordTerm("engine");
        verify(suggestService).recordTerm("crawler");

        // Verify query cache cleared on new page indexed
        verify(queryCache).clear();
    }

    @Test
    void indexPage_ReindexingSamePage_ShouldBeIdempotentWithoutDoubleCounting() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(redisTemplate.opsForHash()).thenReturn(hashOperations);
        when(valueOperations.get("doclen:10")).thenReturn("6");

        indexService.indexPage(10L, "Fast search engines and fast crawlers");

        // Reindexing same length: docCount and totalLength must NOT be incremented
        verify(valueOperations, never()).increment(eq("stats:docCount"), anyLong());
        verify(valueOperations, never()).increment(eq("stats:totalLength"), anyLong());
        verify(valueOperations).set("doclen:10", "6");
        verify(queryCache).clear();
    }

    @Test
    void indexPage_ReindexingWithModifiedLength_ShouldAdjustTotalLengthDeltaOnly() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(redisTemplate.opsForHash()).thenReturn(hashOperations);
        when(valueOperations.get("doclen:10")).thenReturn("4");

        // New text has 6 tokens, previously had 4: delta is +2
        indexService.indexPage(10L, "Fast search engines and fast crawlers");

        verify(valueOperations, never()).increment(eq("stats:docCount"), anyLong());
        verify(valueOperations).increment("stats:totalLength", 2L);
        verify(valueOperations).set("doclen:10", "6");
        verify(queryCache).clear();
    }
}
