package com.minisearch.indexer;

import com.minisearch.common.MetricsService;
import com.minisearch.search.QueryCache;
import com.minisearch.search.SuggestService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Service that tokenizes page text, removes stop words, stems terms, updates the Redis inverted index, and maintains autocomplete and cache.
@Service
public class IndexService {

    private static final Logger log = LoggerFactory.getLogger(IndexService.class);

    private static final String INDEX_PREFIX = "idx:";
    private static final String DOC_LEN_PREFIX = "doclen:";
    private static final String STATS_DOC_COUNT = "stats:docCount";
    private static final String STATS_TOTAL_LENGTH = "stats:totalLength";

    private final Tokenizer tokenizer;
    private final StopWords stopWords;
    private final Stemmer stemmer;
    private final StringRedisTemplate redisTemplate;
    private final QueryCache queryCache;
    private final SuggestService suggestService;
    private final MetricsService metricsService;

    public IndexService(Tokenizer tokenizer,
                        StopWords stopWords,
                        Stemmer stemmer,
                        StringRedisTemplate redisTemplate,
                        QueryCache queryCache,
                        SuggestService suggestService,
                        MetricsService metricsService) {
        this.tokenizer = tokenizer;
        this.stopWords = stopWords;
        this.stemmer = stemmer;
        this.redisTemplate = redisTemplate;
        this.queryCache = queryCache;
        this.suggestService = suggestService;
        this.metricsService = metricsService;
    }

    public void indexPage(Long pageId, String text) {
        if (pageId == null || text == null || text.isBlank()) {
            return;
        }

        List<String> rawTokens = tokenizer.tokenize(text);
        int docLength = rawTokens.size();
        if (docLength == 0) {
            return;
        }

        Map<String, Integer> termFrequencies = computeTermFrequencies(rawTokens);

        updateStatsAndDocLength(pageId, docLength);

        for (Map.Entry<String, Integer> entry : termFrequencies.entrySet()) {
            String term = entry.getKey();
            String termKey = INDEX_PREFIX + term;
            redisTemplate.opsForHash().put(termKey, String.valueOf(pageId), String.valueOf(entry.getValue()));
            suggestService.recordTerm(term);
        }

        queryCache.clear();
        metricsService.incrementPagesIndexed();

        log.info("Indexed page {} with {} unique terms (docLength={}) and cleared query cache",
                pageId, termFrequencies.size(), docLength);
    }

    public Map<String, Integer> computeTermFrequencies(List<String> tokens) {
        Map<String, Integer> termFrequencies = new HashMap<>();
        for (String token : tokens) {
            if (!stopWords.isStopWord(token)) {
                String stemmedTerm = stemmer.stem(token);
                if (!stemmedTerm.isBlank()) {
                    termFrequencies.put(stemmedTerm, termFrequencies.getOrDefault(stemmedTerm, 0) + 1);
                }
            }
        }
        return termFrequencies;
    }

    private void updateStatsAndDocLength(Long pageId, int docLength) {
        String docLenKey = DOC_LEN_PREFIX + pageId;
        String existingLengthStr = redisTemplate.opsForValue().get(docLenKey);

        if (existingLengthStr == null) {
            redisTemplate.opsForValue().increment(STATS_DOC_COUNT, 1);
            redisTemplate.opsForValue().increment(STATS_TOTAL_LENGTH, docLength);
        } else {
            long previousLength = Long.parseLong(existingLengthStr);
            long lengthDiff = docLength - previousLength;
            if (lengthDiff != 0) {
                redisTemplate.opsForValue().increment(STATS_TOTAL_LENGTH, lengthDiff);
            }
        }

        redisTemplate.opsForValue().set(docLenKey, String.valueOf(docLength));
    }
}
