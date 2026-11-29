package com.minisearch.search;

import com.minisearch.common.MetricsService;
import com.minisearch.indexer.Stemmer;
import com.minisearch.indexer.StopWords;
import com.minisearch.indexer.Tokenizer;
import com.minisearch.page.Page;
import com.minisearch.page.PageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

// Unit tests validating the end-to-end BM25 ranking pipeline, snippet generation, and query caching.
@ExtendWith(MockitoExtension.class)
class SearchServiceTest {

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @Mock
    private HashOperations<String, Object, Object> hashOperations;

    @Mock
    private PageRepository pageRepository;

    @Mock
    private QueryCache queryCache;

    @Mock
    private SuggestService suggestService;

    @Mock
    private MetricsService metricsService;

    private SearchService searchService;
    private SnippetBuilder snippetBuilder;

    @BeforeEach
    void setUp() {
        Tokenizer tokenizer = new Tokenizer();
        StopWords stopWords = new StopWords();
        Stemmer stemmer = new Stemmer();
        Bm25Scorer bm25Scorer = new Bm25Scorer();
        snippetBuilder = new SnippetBuilder();

        searchService = new SearchService(
                tokenizer,
                stopWords,
                stemmer,
                bm25Scorer,
                redisTemplate,
                pageRepository,
                snippetBuilder,
                queryCache,
                suggestService,
                metricsService
        );
    }

    @Test
    void search_WhenCacheHit_ShouldReturnCachedResponseImmediately() {
        SearchResultItem item = new SearchResultItem(1L, "https://example.com", "Title", "Cached snippet", 3.0);
        SearchResponse cachedResponse = new SearchResponse("test", 0, 10, 1, List.of(item));

        when(queryCache.get("test", 0, 10)).thenReturn(Optional.of(cachedResponse));

        SearchResponse result = searchService.search("test", 0, 10);

        assertEquals("test", result.getQuery());
        assertEquals("Cached snippet", result.getResults().get(0).getSnippet());
        verify(redisTemplate, never()).opsForValue();
    }

    @Test
    void search_ShouldRankDocumentsAccordingToBm25ScoreAndBuildSnippets() {
        when(queryCache.get("crawlers", 0, 10)).thenReturn(Optional.empty());

        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(redisTemplate.opsForHash()).thenReturn(hashOperations);

        when(valueOperations.get("stats:docCount")).thenReturn("2");
        when(valueOperations.get("stats:totalLength")).thenReturn("40");

        when(valueOperations.get("doclen:1")).thenReturn("10");
        when(valueOperations.get("doclen:2")).thenReturn("30");

        when(hashOperations.entries("idx:crawler")).thenReturn(Map.of("1", "2", "2", "1"));

        Page page1 = new Page(1L, "https://example.com/fast-crawler", "Fast Crawler Guide",
                "Learn how a fast crawler traverses pages quickly using queues.", 10, 0);
        page1.setId(1L);

        Page page2 = new Page(1L, "https://example.com/general-web", "General Web Article",
                "A general article covering internet infrastructure and web search.", 30, 0);
        page2.setId(2L);

        when(pageRepository.findAllById(List.of(1L, 2L))).thenReturn(List.of(page1, page2));

        SearchResponse response = searchService.search("crawlers", 0, 10);

        assertEquals("crawlers", response.getQuery());
        assertEquals(2, response.getTotalHits());
        assertEquals(2, response.getResults().size());

        SearchResultItem firstResult = response.getResults().get(0);
        SearchResultItem secondResult = response.getResults().get(1);

        assertEquals(1L, firstResult.getPageId());
        assertEquals("Fast Crawler Guide", firstResult.getTitle());
        assertTrue(firstResult.getSnippet().toLowerCase().contains("crawler"));

        assertEquals(2L, secondResult.getPageId());
        assertEquals("General Web Article", secondResult.getTitle());

        assertTrue(firstResult.getScore() > secondResult.getScore(),
                "Document 1 (tf=2, len=10) must rank strictly higher than Document 2 (tf=1, len=30)");

        verify(queryCache).put(eq("crawlers"), eq(0), eq(10), any(SearchResponse.class));
    }
}
