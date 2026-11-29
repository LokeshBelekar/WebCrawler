package com.minisearch.crawljob;

import com.minisearch.common.ResourceNotFoundException;
import com.minisearch.common.UrlMessage;
import com.minisearch.crawler.CrawlerProducer;
import org.springframework.stereotype.Service;

import java.util.List;

// Service coordinating crawl job registration, lifecycle tracking, and querying.
@Service
public class CrawlJobService {

    private final CrawlJobRepository crawlJobRepository;
    private final CrawlerProducer crawlerProducer;

    public CrawlJobService(CrawlJobRepository crawlJobRepository, CrawlerProducer crawlerProducer) {
        this.crawlJobRepository = crawlJobRepository;
        this.crawlerProducer = crawlerProducer;
    }

    public CrawlJobResponse createJob(CreateCrawlJobRequest request) {
        CrawlJob job = new CrawlJob(
                request.getSeedUrl(),
                request.getMaxDepth(),
                request.getMaxPages(),
                "RUNNING"
        );
        CrawlJob savedJob = crawlJobRepository.save(job);

        crawlerProducer.sendUrl(new UrlMessage(savedJob.getId(), savedJob.getSeedUrl(), 0));

        return CrawlJobResponse.fromEntity(savedJob);
    }

    public CrawlJobResponse getJobById(Long id) {
        CrawlJob job = crawlJobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Crawl job with id " + id + " not found"));
        return CrawlJobResponse.fromEntity(job);
    }

    public List<CrawlJobResponse> getAllJobs() {
        return crawlJobRepository.findAllByOrderByIdDesc().stream()
                .map(CrawlJobResponse::fromEntity)
                .toList();
    }
}
