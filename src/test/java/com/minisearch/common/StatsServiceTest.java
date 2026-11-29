package com.minisearch.common;

import com.minisearch.config.RabbitConfig;
import com.minisearch.page.PageRepository;
import com.minisearch.search.SuggestService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;

import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

// Unit tests validating retrieval and calculation of corpus, index, and queue metrics.
@ExtendWith(MockitoExtension.class)
class StatsServiceTest {

    @Mock
    private PageRepository pageRepository;

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ZSetOperations<String, String> zSetOperations;

    @Mock
    private RabbitAdmin rabbitAdmin;

    private StatsService statsService;

    @BeforeEach
    void setUp() {
        statsService = new StatsService(pageRepository, redisTemplate, rabbitAdmin);
    }

    @Test
    void getStats_ShouldAggregateMetricsCorrectly() {
        when(pageRepository.count()).thenReturn(150L);

        when(redisTemplate.opsForZSet()).thenReturn(zSetOperations);
        when(zSetOperations.size(SuggestService.SUGGEST_KEY)).thenReturn(3200L);

        Properties urlProps = new Properties();
        urlProps.put(RabbitAdmin.QUEUE_MESSAGE_COUNT, 12);
        when(rabbitAdmin.getQueueProperties(RabbitConfig.URL_QUEUE)).thenReturn(urlProps);

        Properties pageProps = new Properties();
        pageProps.put(RabbitAdmin.QUEUE_MESSAGE_COUNT, 3);
        when(rabbitAdmin.getQueueProperties(RabbitConfig.PAGE_QUEUE)).thenReturn(pageProps);

        StatsResponse stats = statsService.getStats();

        assertEquals(150L, stats.getTotalPages());
        assertEquals(3200L, stats.getTotalTerms());
        assertEquals(12, stats.getUrlQueueSize());
        assertEquals(3, stats.getPageQueueSize());
    }
}
