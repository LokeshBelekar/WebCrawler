package com.minisearch.common;

import com.minisearch.config.RabbitConfig;
import com.minisearch.page.PageRepository;
import com.minisearch.search.SuggestService;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

// Service gathering runtime statistics from PostgreSQL, Redis, and RabbitMQ message queues.
@Service
public class StatsService {

    private final PageRepository pageRepository;
    private final StringRedisTemplate redisTemplate;
    private final RabbitAdmin rabbitAdmin;

    public StatsService(PageRepository pageRepository, StringRedisTemplate redisTemplate, RabbitAdmin rabbitAdmin) {
        this.pageRepository = pageRepository;
        this.redisTemplate = redisTemplate;
        this.rabbitAdmin = rabbitAdmin;
    }

    public StatsResponse getStats() {
        long totalPages = pageRepository.count();

        Long termsCount = redisTemplate.opsForZSet().size(SuggestService.SUGGEST_KEY);
        long totalTerms = termsCount != null ? termsCount : 0L;

        int urlQueueSize = getQueueSize(RabbitConfig.URL_QUEUE);
        int pageQueueSize = getQueueSize(RabbitConfig.PAGE_QUEUE);

        Map<String, Long> topTerms = new LinkedHashMap<>();
        try {
            Set<ZSetOperations.TypedTuple<String>> tuples = redisTemplate.opsForZSet()
                    .reverseRangeWithScores(SuggestService.SUGGEST_KEY, 0, 7);
            if (tuples != null) {
                for (ZSetOperations.TypedTuple<String> tuple : tuples) {
                    if (tuple.getValue() != null && tuple.getScore() != null) {
                        topTerms.put(tuple.getValue(), tuple.getScore().longValue());
                    }
                }
            }
        } catch (Exception ignored) {
        }

        return new StatsResponse(totalPages, totalTerms, urlQueueSize, pageQueueSize, topTerms);
    }

    private int getQueueSize(String queueName) {
        try {
            Properties properties = rabbitAdmin.getQueueProperties(queueName);
            if (properties != null) {
                Object count = properties.get(RabbitAdmin.QUEUE_MESSAGE_COUNT);
                if (count instanceof Integer) {
                    return (Integer) count;
                }
            }
        } catch (Exception ignored) {
            // Broker may be unavailable in offline test environments
        }
        return 0;
    }
}
