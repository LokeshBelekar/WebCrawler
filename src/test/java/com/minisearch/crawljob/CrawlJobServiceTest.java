package com.minisearch.crawljob;

import com.minisearch.common.UrlMessage;
import com.minisearch.crawler.CrawlerProducer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Unit tests verifying CrawlJobService job creation, database saving, and seed URL publishing.
@ExtendWith(MockitoExtension.class)
class CrawlJobServiceTest {

    @Mock
    private CrawlJobRepository crawlJobRepository;

    @Mock
    private CrawlerProducer crawlerProducer;

    private CrawlJobService crawlJobService;

    @BeforeEach
    void setUp() {
        crawlJobService = new CrawlJobService(crawlJobRepository, crawlerProducer);
    }

    @Test
    void createJob_ShouldPersistJobAndPublishSeedUrlMessage() {
        CreateCrawlJobRequest request = new CreateCrawlJobRequest("https://example.com", 2, 20);

        CrawlJob savedJob = new CrawlJob("https://example.com", 2, 20, "RUNNING");
        savedJob.setId(42L);

        when(crawlJobRepository.save(any(CrawlJob.class))).thenReturn(savedJob);

        CrawlJobResponse response = crawlJobService.createJob(request);

        assertNotNull(response);
        assertEquals(42L, response.getId());
        assertEquals("RUNNING", response.getStatus());

        ArgumentCaptor<UrlMessage> messageCaptor = ArgumentCaptor.forClass(UrlMessage.class);
        verify(crawlerProducer).sendUrl(messageCaptor.capture());
        assertEquals(42L, messageCaptor.getValue().getJobId());
        assertEquals("https://example.com", messageCaptor.getValue().getUrl());
        assertEquals(0, messageCaptor.getValue().getDepth());
    }

    @Test
    void getJobById_ShouldReturnJobWhenFound() {
        CrawlJob job = new CrawlJob("https://example.com", 1, 10, "COMPLETED");
        job.setId(42L);

        when(crawlJobRepository.findById(42L)).thenReturn(Optional.of(job));

        CrawlJobResponse response = crawlJobService.getJobById(42L);

        assertEquals(42L, response.getId());
        assertEquals("COMPLETED", response.getStatus());
    }
}

