package com.minisearch.search;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Set;

// Service providing keyword suggestions by ranking prefix-matched terms by document frequency using a Redis sorted set.
@Service
public class SuggestService {

    public static final String SUGGEST_KEY = "terms:autocomplete";
    private static final int MAX_CANDIDATE_TERMS = 1000;
    private static final int DEFAULT_SUGGESTION_LIMIT = 5;

    private final StringRedisTemplate redisTemplate;

    public SuggestService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void recordTerm(String term) {
        if (term != null && !term.isBlank()) {
            redisTemplate.opsForZSet().incrementScore(SUGGEST_KEY, term.trim().toLowerCase(), 1.0);
        }
    }

    public List<String> suggest(String prefix) {
        String normalizedPrefix = prefix != null ? prefix.trim().toLowerCase() : "";

        Set<String> termsByScore = redisTemplate.opsForZSet().reverseRange(SUGGEST_KEY, 0, MAX_CANDIDATE_TERMS);
        if (termsByScore == null || termsByScore.isEmpty()) {
            return Collections.emptyList();
        }

        return termsByScore.stream()
                .filter(term -> term.startsWith(normalizedPrefix))
                .limit(DEFAULT_SUGGESTION_LIMIT)
                .toList();
    }
}
