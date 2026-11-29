package com.minisearch.crawler;

import com.minisearch.common.MetricsService;
import com.minisearch.common.PageMessage;
import com.minisearch.common.UrlMessage;
import com.minisearch.crawljob.CrawlJob;
import com.minisearch.crawljob.CrawlJobRepository;
import com.minisearch.page.Page;
import com.minisearch.page.PageRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.Set;

// Service containing the core crawling logic, enforcing deduplication, politeness, and robots.txt rules.
@Service
public class CrawlerService {

    private static final Logger log = LoggerFactory.getLogger(CrawlerService.class);
    private static final long REQUEUE_DELAY_MILLIS = 500;

    private final CrawlJobRepository crawlJobRepository;
    private final PageRepository pageRepository;
    private final FetchService fetchService;
    private final LinkExtractor linkExtractor;
    private final CrawlerProducer crawlerProducer;
    private final VisitedService visitedService;
    private final PolitenessService politenessService;
    private final RobotsChecker robotsChecker;
    private final CrawlerTrapGuard crawlerTrapGuard;
    private final MetricsService metricsService;

    public CrawlerService(CrawlJobRepository crawlJobRepository,
                          PageRepository pageRepository,
                          FetchService fetchService,
                          LinkExtractor linkExtractor,
                          CrawlerProducer crawlerProducer,
                          VisitedService visitedService,
                          PolitenessService politenessService,
                          RobotsChecker robotsChecker,
                          CrawlerTrapGuard crawlerTrapGuard,
                          MetricsService metricsService) {
        this.crawlJobRepository = crawlJobRepository;
        this.pageRepository = pageRepository;
        this.fetchService = fetchService;
        this.linkExtractor = linkExtractor;
        this.crawlerProducer = crawlerProducer;
        this.visitedService = visitedService;
        this.politenessService = politenessService;
        this.robotsChecker = robotsChecker;
        this.crawlerTrapGuard = crawlerTrapGuard;
        this.metricsService = metricsService;
    }

    public void processUrl(UrlMessage message) {
        Optional<CrawlJob> optionalJob = crawlJobRepository.findById(message.getJobId());
        if (optionalJob.isEmpty()) {
            log.warn("Job {} does not exist, dropping message for {}", message.getJobId(), message.getUrl());
            return;
        }

        CrawlJob job = optionalJob.get();

        if (job.getPagesCrawled() >= job.getMaxPages()) {
            completeJobIfNeeded(job);
            return;
        }

        if (message.getDepth() > job.getMaxDepth()) {
            return;
        }

        String domain = politenessService.extractDomain(message.getUrl());
        if (!crawlerTrapGuard.isSafeUrl(job.getId(), message.getUrl(), domain)) {
            return;
        }

        if (politenessService.isPolitenessLocked(domain)) {
            log.debug("Domain {} is politeness locked, requeuing {}", domain, message.getUrl());
            delayAndRequeue(message);
            return;
        }

        politenessService.applyLock(domain);

        boolean isNew = visitedService.markIfUnvisited(job.getId(), message.getUrl());
        if (!isNew) {
            log.debug("URL {} already visited for job {}, skipping", message.getUrl(), job.getId());
            return;
        }

        if (!robotsChecker.isAllowed(message.getUrl())) {
            log.info("URL {} is disallowed by robots.txt, skipping", message.getUrl());
            return;
        }

        Optional<FetchedPage> fetchedOptional = fetchService.fetch(message.getUrl());
        if (fetchedOptional.isEmpty()) {
            metricsService.incrementFailures();
            return;
        }

        FetchedPage fetchedPage = fetchedOptional.get();

        Page pageEntity = new Page(
                job.getId(),
                fetchedPage.getUrl(),
                fetchedPage.getTitle(),
                fetchedPage.getContentPreview(),
                fetchedPage.getWordCount(),
                message.getDepth()
        );
        Page savedPage = pageRepository.save(pageEntity);
        crawlerTrapGuard.incrementDomainPageCount(job.getId(), domain);
        metricsService.incrementPagesCrawled();

        job.setPagesCrawled(job.getPagesCrawled() + 1);
        if (job.getPagesCrawled() >= job.getMaxPages()) {
            job.setStatus("COMPLETED");
        }
        crawlJobRepository.save(job);

        crawlerProducer.sendPage(new PageMessage(savedPage.getId(), fetchedPage.getText()));

        if (message.getDepth() < job.getMaxDepth() && job.getPagesCrawled() < job.getMaxPages()) {
            Set<String> childLinks = linkExtractor.extractLinks(fetchedPage.getDocument());
            for (String link : childLinks) {
                crawlerProducer.sendUrl(new UrlMessage(job.getId(), link, message.getDepth() + 1));
            }
        }
    }

    private void delayAndRequeue(UrlMessage message) {
        try {
            Thread.sleep(REQUEUE_DELAY_MILLIS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        crawlerProducer.sendUrl(message);
    }

    private void completeJobIfNeeded(CrawlJob job) {
        if (!"COMPLETED".equals(job.getStatus())) {
            job.setStatus("COMPLETED");
            crawlJobRepository.save(job);
        }
    }
}
