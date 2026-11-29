package com.minisearch.crawler;

import com.minisearch.crawljob.CrawlJob;
import com.minisearch.crawljob.CrawlJobRepository;
import com.minisearch.page.Page;
import com.minisearch.page.PageRepository;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

// Unit tests verifying the BFS traversal, depth limits, and page persistence in BasicCrawlerService.
@ExtendWith(MockitoExtension.class)
class BasicCrawlerServiceTest {

    @Mock
    private CrawlJobRepository crawlJobRepository;

    @Mock
    private PageRepository pageRepository;

    @Mock
    private FetchService fetchService;

    @Mock
    private LinkExtractor linkExtractor;

    private BasicCrawlerService basicCrawlerService;

    @BeforeEach
    void setUp() {
        basicCrawlerService = new BasicCrawlerService(
                crawlJobRepository,
                pageRepository,
                fetchService,
                linkExtractor
        );
    }

    @Test
    void crawl_ShouldTraversePagesUpToMaxPagesAndCompleteJob() {
        CrawlJob job = new CrawlJob("https://example.com", 2, 2, "SUBMITTED");
        job.setId(1L);

        when(crawlJobRepository.findById(1L)).thenReturn(Optional.of(job));
        when(linkExtractor.normalize("https://example.com")).thenReturn(Optional.of("https://example.com"));

        Document seedDoc = Jsoup.parse("<html><body><a href=\"/subpage\">Subpage</a></body></html>", "https://example.com");
        FetchedPage seedPage = new FetchedPage("https://example.com", "Seed Title", "Seed preview", 10, "Seed text content", seedDoc);

        Document childDoc = Jsoup.parse("<html><body>Child content</body></html>", "https://example.com/subpage");
        FetchedPage childPage = new FetchedPage("https://example.com/subpage", "Child Title", "Child preview", 5, "Child text content", childDoc);

        when(fetchService.fetch("https://example.com")).thenReturn(Optional.of(seedPage));
        when(fetchService.fetch("https://example.com/subpage")).thenReturn(Optional.of(childPage));

        when(linkExtractor.extractLinks(seedDoc)).thenReturn(Set.of("https://example.com/subpage"));

        basicCrawlerService.crawl(1L);

        verify(pageRepository, times(2)).save(any(Page.class));
        assertEquals("COMPLETED", job.getStatus());
        assertEquals(2, job.getPagesCrawled());
    }
}

