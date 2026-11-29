package com.minisearch.crawler;

import com.minisearch.common.MetricsService;
import com.minisearch.common.PageMessage;
import com.minisearch.common.UrlMessage;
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
import static org.mockito.Mockito.*;

// Unit tests validating CrawlerService URL processing with Redis dedup, politeness delays, and robots.txt filtering.
@ExtendWith(MockitoExtension.class)
class CrawlerServiceTest {

    @Mock
    private CrawlJobRepository crawlJobRepository;

    @Mock
    private PageRepository pageRepository;

    @Mock
    private FetchService fetchService;

    @Mock
    private LinkExtractor linkExtractor;

    @Mock
    private CrawlerProducer crawlerProducer;

    @Mock
    private VisitedService visitedService;

    @Mock
    private PolitenessService politenessService;

    @Mock
    private RobotsChecker robotsChecker;

    @Mock
    private CrawlerTrapGuard crawlerTrapGuard;

    @Mock
    private MetricsService metricsService;

    private CrawlerService crawlerService;

    @BeforeEach
    void setUp() {
        crawlerService = new CrawlerService(
                crawlJobRepository,
                pageRepository,
                fetchService,
                linkExtractor,
                crawlerProducer,
                visitedService,
                politenessService,
                robotsChecker,
                crawlerTrapGuard,
                metricsService
        );
    }

    @Test
    void processUrl_ShouldSavePageAndPublishChildLinksAndPageMessage() {
        CrawlJob job = new CrawlJob("https://example.com", 2, 5, "RUNNING");
        job.setId(10L);

        when(crawlJobRepository.findById(10L)).thenReturn(Optional.of(job));
        when(politenessService.extractDomain("https://example.com")).thenReturn("example.com");
        when(crawlerTrapGuard.isSafeUrl(10L, "https://example.com", "example.com")).thenReturn(true);
        when(politenessService.isPolitenessLocked("example.com")).thenReturn(false);
        when(visitedService.markIfUnvisited(10L, "https://example.com")).thenReturn(true);
        when(robotsChecker.isAllowed("https://example.com")).thenReturn(true);

        Document doc = Jsoup.parse("<html><body><a href=\"/docs\">Docs</a> Hello world</body></html>", "https://example.com");
        FetchedPage fetchedPage = new FetchedPage("https://example.com", "Example Title", "Hello world", 2, "Hello world", doc);

        when(fetchService.fetch("https://example.com")).thenReturn(Optional.of(fetchedPage));

        Page savedPage = new Page(10L, "https://example.com", "Example Title", "Hello world", 2, 0);
        savedPage.setId(100L);
        when(pageRepository.save(any(Page.class))).thenReturn(savedPage);

        when(linkExtractor.extractLinks(doc)).thenReturn(Set.of("https://example.com/docs"));

        UrlMessage incoming = new UrlMessage(10L, "https://example.com", 0);
        crawlerService.processUrl(incoming);

        verify(politenessService).applyLock("example.com");
        verify(visitedService).markIfUnvisited(10L, "https://example.com");
        verify(pageRepository).save(any(Page.class));
        verify(metricsService).incrementPagesCrawled();
        assertEquals(1, job.getPagesCrawled());

        ArgumentCaptor<PageMessage> pageMessageCaptor = ArgumentCaptor.forClass(PageMessage.class);
        verify(crawlerProducer).sendPage(pageMessageCaptor.capture());
        assertEquals(100L, pageMessageCaptor.getValue().getPageId());
        assertEquals("Hello world", pageMessageCaptor.getValue().getText());

        ArgumentCaptor<UrlMessage> urlMessageCaptor = ArgumentCaptor.forClass(UrlMessage.class);
        verify(crawlerProducer).sendUrl(urlMessageCaptor.capture());
        assertEquals("https://example.com/docs", urlMessageCaptor.getValue().getUrl());
        assertEquals(1, urlMessageCaptor.getValue().getDepth());
    }

    @Test
    void processUrl_WhenDomainIsPolitenessLocked_ShouldRequeueMessage() {
        CrawlJob job = new CrawlJob("https://example.com", 2, 5, "RUNNING");
        job.setId(10L);

        when(crawlJobRepository.findById(10L)).thenReturn(Optional.of(job));
        when(politenessService.extractDomain("https://example.com")).thenReturn("example.com");
        when(crawlerTrapGuard.isSafeUrl(10L, "https://example.com", "example.com")).thenReturn(true);
        when(politenessService.isPolitenessLocked("example.com")).thenReturn(true);

        UrlMessage incoming = new UrlMessage(10L, "https://example.com", 0);
        crawlerService.processUrl(incoming);

        verify(crawlerProducer).sendUrl(incoming);
        verify(visitedService, never()).markIfUnvisited(anyLong(), anyString());
        verify(fetchService, never()).fetch(anyString());
    }

    @Test
    void processUrl_WhenUrlAlreadyVisited_ShouldSkipProcessing() {
        CrawlJob job = new CrawlJob("https://example.com", 2, 5, "RUNNING");
        job.setId(10L);

        when(crawlJobRepository.findById(10L)).thenReturn(Optional.of(job));
        when(politenessService.extractDomain("https://example.com")).thenReturn("example.com");
        when(crawlerTrapGuard.isSafeUrl(10L, "https://example.com", "example.com")).thenReturn(true);
        when(politenessService.isPolitenessLocked("example.com")).thenReturn(false);
        when(visitedService.markIfUnvisited(10L, "https://example.com")).thenReturn(false);

        UrlMessage incoming = new UrlMessage(10L, "https://example.com", 0);
        crawlerService.processUrl(incoming);

        verify(politenessService).applyLock("example.com");
        verify(robotsChecker, never()).isAllowed(anyString());
        verify(fetchService, never()).fetch(anyString());
    }

    @Test
    void processUrl_WhenDisallowedByRobotsTxt_ShouldSkipProcessing() {
        CrawlJob job = new CrawlJob("https://example.com/admin", 2, 5, "RUNNING");
        job.setId(10L);

        when(crawlJobRepository.findById(10L)).thenReturn(Optional.of(job));
        when(politenessService.extractDomain("https://example.com/admin")).thenReturn("example.com");
        when(crawlerTrapGuard.isSafeUrl(10L, "https://example.com/admin", "example.com")).thenReturn(true);
        when(politenessService.isPolitenessLocked("example.com")).thenReturn(false);
        when(visitedService.markIfUnvisited(10L, "https://example.com/admin")).thenReturn(true);
        when(robotsChecker.isAllowed("https://example.com/admin")).thenReturn(false);

        UrlMessage incoming = new UrlMessage(10L, "https://example.com/admin", 0);
        crawlerService.processUrl(incoming);

        verify(fetchService, never()).fetch(anyString());
        verify(pageRepository, never()).save(any(Page.class));
    }

    @Test
    void processUrl_WhenTrapGuardRejectsUrl_ShouldSkipProcessing() {
        CrawlJob job = new CrawlJob("https://example.com/trap", 2, 5, "RUNNING");
        job.setId(10L);

        when(crawlJobRepository.findById(10L)).thenReturn(Optional.of(job));
        when(politenessService.extractDomain("https://example.com/trap")).thenReturn("example.com");
        when(crawlerTrapGuard.isSafeUrl(10L, "https://example.com/trap", "example.com")).thenReturn(false);

        UrlMessage incoming = new UrlMessage(10L, "https://example.com/trap", 0);
        crawlerService.processUrl(incoming);

        verify(politenessService, never()).isPolitenessLocked(anyString());
        verify(visitedService, never()).markIfUnvisited(anyLong(), anyString());
        verify(fetchService, never()).fetch(anyString());
    }
}
