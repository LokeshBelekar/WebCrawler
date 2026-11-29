package com.minisearch.crawler;

import com.minisearch.crawljob.CrawlJob;
import com.minisearch.crawljob.CrawlJobRepository;
import com.minisearch.page.Page;
import com.minisearch.page.PageRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

// Service executing a single-threaded breadth-first crawl across web pages for a job.
@Service
public class BasicCrawlerService {

    private static final Logger log = LoggerFactory.getLogger(BasicCrawlerService.class);

    private final CrawlJobRepository crawlJobRepository;
    private final PageRepository pageRepository;
    private final FetchService fetchService;
    private final LinkExtractor linkExtractor;

    public BasicCrawlerService(CrawlJobRepository crawlJobRepository,
                               PageRepository pageRepository,
                               FetchService fetchService,
                               LinkExtractor linkExtractor) {
        this.crawlJobRepository = crawlJobRepository;
        this.pageRepository = pageRepository;
        this.fetchService = fetchService;
        this.linkExtractor = linkExtractor;
    }

    public void crawlAsync(Long jobId) {
        CompletableFuture.runAsync(() -> crawl(jobId));
    }

    public void crawl(Long jobId) {
        Optional<CrawlJob> optionalJob = crawlJobRepository.findById(jobId);
        if (optionalJob.isEmpty()) {
            log.warn("Crawl job {} not found, aborting crawl", jobId);
            return;
        }

        CrawlJob job = optionalJob.get();
        job.setStatus("RUNNING");
        crawlJobRepository.save(job);

        Queue<CrawlItem> queue = new ArrayDeque<>();
        Set<String> visited = new HashSet<>();

        Optional<String> normalizedSeed = linkExtractor.normalize(job.getSeedUrl());
        if (normalizedSeed.isEmpty()) {
            log.error("Invalid seed URL for job {}: {}", jobId, job.getSeedUrl());
            job.setStatus("FAILED");
            crawlJobRepository.save(job);
            return;
        }

        String seedUrl = normalizedSeed.get();
        visited.add(seedUrl);
        queue.add(new CrawlItem(seedUrl, 0));

        try {
            while (!queue.isEmpty() && job.getPagesCrawled() < job.getMaxPages()) {
                CrawlItem currentItem = queue.poll();
                if (currentItem.getDepth() > job.getMaxDepth()) {
                    continue;
                }

                Optional<FetchedPage> fetchedOptional = fetchService.fetch(currentItem.getUrl());
                if (fetchedOptional.isEmpty()) {
                    continue;
                }

                FetchedPage fetchedPage = fetchedOptional.get();

                Page pageEntity = new Page(
                        job.getId(),
                        fetchedPage.getUrl(),
                        fetchedPage.getTitle(),
                        fetchedPage.getContentPreview(),
                        fetchedPage.getWordCount(),
                        currentItem.getDepth()
                );
                pageRepository.save(pageEntity);

                job.setPagesCrawled(job.getPagesCrawled() + 1);
                crawlJobRepository.save(job);

                if (currentItem.getDepth() < job.getMaxDepth() && job.getPagesCrawled() < job.getMaxPages()) {
                    Set<String> childLinks = linkExtractor.extractLinks(fetchedPage.getDocument());
                    for (String link : childLinks) {
                        if (visited.add(link)) {
                            queue.add(new CrawlItem(link, currentItem.getDepth() + 1));
                        }
                    }
                }
            }

            job.setStatus("COMPLETED");
            crawlJobRepository.save(job);
            log.info("Crawl job {} completed successfully with {} pages crawled", jobId, job.getPagesCrawled());
        } catch (Exception e) {
            log.error("Error executing crawl job {}: {}", jobId, e.getMessage(), e);
            job.setStatus("FAILED");
            crawlJobRepository.save(job);
        }
    }
}

