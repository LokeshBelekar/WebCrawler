package com.minisearch.search;

import com.minisearch.common.MetricsService;
import com.minisearch.indexer.Stemmer;
import com.minisearch.indexer.StopWords;
import com.minisearch.indexer.Tokenizer;
import com.minisearch.page.Page;
import com.minisearch.page.PageRepository;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

// Service executing BM25-ranked keyword searches with query caching, snippet generation, and suggestions.
@Service
public class SearchService {

    private static final String INDEX_PREFIX = "idx:";
    private static final String DOC_LEN_PREFIX = "doclen:";
    private static final String STATS_DOC_COUNT = "stats:docCount";
    private static final String STATS_TOTAL_LENGTH = "stats:totalLength";

    private final Tokenizer tokenizer;
    private final StopWords stopWords;
    private final Stemmer stemmer;
    private final Bm25Scorer bm25Scorer;
    private final StringRedisTemplate redisTemplate;
    private final PageRepository pageRepository;
    private final SnippetBuilder snippetBuilder;
    private final QueryCache queryCache;
    private final SuggestService suggestService;
    private final MetricsService metricsService;

    public SearchService(Tokenizer tokenizer,
                         StopWords stopWords,
                         Stemmer stemmer,
                         Bm25Scorer bm25Scorer,
                         StringRedisTemplate redisTemplate,
                         PageRepository pageRepository,
                         SnippetBuilder snippetBuilder,
                         QueryCache queryCache,
                         SuggestService suggestService,
                         MetricsService metricsService) {
        this.tokenizer = tokenizer;
        this.stopWords = stopWords;
        this.stemmer = stemmer;
        this.bm25Scorer = bm25Scorer;
        this.redisTemplate = redisTemplate;
        this.pageRepository = pageRepository;
        this.snippetBuilder = snippetBuilder;
        this.queryCache = queryCache;
        this.suggestService = suggestService;
        this.metricsService = metricsService;
    }

    public SearchResponse search(String query, int page, int size) {
        if (query == null || query.isBlank() || size <= 0 || page < 0) {
            return new SearchResponse(query, page, size, 0, Collections.emptyList());
        }

        metricsService.incrementSearches();

        Optional<SearchResponse> cached = queryCache.get(query, page, size);
        if (cached.isPresent()) {
            metricsService.incrementCacheHits();
            return cached.get();
        }

        List<String> queryTerms = extractQueryTerms(query);
        if (queryTerms.isEmpty()) {
            return new SearchResponse(query, page, size, 0, Collections.emptyList());
        }

        String docCountStr = redisTemplate.opsForValue().get(STATS_DOC_COUNT);
        String totalLenStr = redisTemplate.opsForValue().get(STATS_TOTAL_LENGTH);

        if (docCountStr == null || totalLenStr == null) {
            return new SearchResponse(query, page, size, 0, Collections.emptyList());
        }

        int totalDocs = Integer.parseInt(docCountStr);
        long totalLength = Long.parseLong(totalLenStr);
        if (totalDocs <= 0) {
            return new SearchResponse(query, page, size, 0, Collections.emptyList());
        }

        double avgDocLength = (double) totalLength / (double) totalDocs;

        Map<Long, Double> pageScores = new HashMap<>();

        for (String term : queryTerms) {
            Map<Object, Object> postings = redisTemplate.opsForHash().entries(INDEX_PREFIX + term);
            if (postings.isEmpty()) {
                continue;
            }

            int docsWithTerm = postings.size();

            for (Map.Entry<Object, Object> entry : postings.entrySet()) {
                Long pageId = Long.parseLong(entry.getKey().toString());
                int tf = Integer.parseInt(entry.getValue().toString());

                int docLength = getDocumentLength(pageId, (int) avgDocLength);
                double termScore = bm25Scorer.scoreTerm(tf, docLength, avgDocLength, totalDocs, docsWithTerm);

                pageScores.put(pageId, pageScores.getOrDefault(pageId, 0.0) + termScore);
            }
        }

        if (pageScores.isEmpty()) {
            SearchResponse emptyResponse = new SearchResponse(query, page, size, 0, Collections.emptyList());
            queryCache.put(query, page, size, emptyResponse);
            return emptyResponse;
        }

        List<Map.Entry<Long, Double>> sortedPages = pageScores.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .toList();

        int totalHits = sortedPages.size();
        int fromIndex = page * size;
        if (fromIndex >= totalHits) {
            SearchResponse emptyPageResponse = new SearchResponse(query, page, size, totalHits, Collections.emptyList());
            queryCache.put(query, page, size, emptyPageResponse);
            return emptyPageResponse;
        }

        int toIndex = Math.min(fromIndex + size, totalHits);
        List<Map.Entry<Long, Double>> pageSlice = sortedPages.subList(fromIndex, toIndex);

        List<SearchResultItem> results = buildResultItems(pageSlice, queryTerms);

        SearchResponse response = new SearchResponse(query, page, size, totalHits, results);
        queryCache.put(query, page, size, response);

        return response;
    }

    public List<String> suggest(String prefix) {
        return suggestService.suggest(prefix);
    }

    public List<String> extractQueryTerms(String query) {
        List<String> rawTokens = tokenizer.tokenize(query);
        List<String> filteredTokens = rawTokens.stream()
                .filter(token -> !stopWords.isStopWord(token))
                .toList();

        List<String> targetTokens = filteredTokens.isEmpty() ? rawTokens : filteredTokens;

        return targetTokens.stream()
                .map(stemmer::stem)
                .filter(term -> !term.isBlank())
                .distinct()
                .toList();
    }

    private int getDocumentLength(Long pageId, int fallbackLength) {
        String docLenStr = redisTemplate.opsForValue().get(DOC_LEN_PREFIX + pageId);
        if (docLenStr != null) {
            try {
                return Integer.parseInt(docLenStr);
            } catch (NumberFormatException e) {
                return fallbackLength;
            }
        }
        return fallbackLength;
    }

    private List<SearchResultItem> buildResultItems(List<Map.Entry<Long, Double>> pageSlice, List<String> queryTerms) {
        List<Long> pageIds = pageSlice.stream().map(Map.Entry::getKey).toList();
        List<Page> pages = pageRepository.findAllById(pageIds);
        Map<Long, Page> pageMap = pages.stream().collect(Collectors.toMap(Page::getId, p -> p));

        List<SearchResultItem> items = new ArrayList<>();
        for (Map.Entry<Long, Double> entry : pageSlice) {
            Long pageId = entry.getKey();
            Page page = pageMap.get(pageId);
            if (page != null) {
                double roundedScore = Math.round(entry.getValue() * 10000.0) / 10000.0;
                String snippet = snippetBuilder.buildSnippet(page.getContentPreview(), queryTerms);
                items.add(new SearchResultItem(page.getId(), page.getUrl(), page.getTitle(), snippet, roundedScore));
            }
        }
        return items;
    }
}
