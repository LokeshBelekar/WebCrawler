package com.minisearch.crawljob;

import java.time.Instant;

// Data transfer object representing the status and details of a crawl job.
public class CrawlJobResponse {

    private Long id;
    private String seedUrl;
    private int maxDepth;
    private int maxPages;
    private String status;
    private int pagesCrawled;
    private Instant createdAt;

    public CrawlJobResponse() {
    }

    public CrawlJobResponse(Long id, String seedUrl, int maxDepth, int maxPages,
                            String status, int pagesCrawled, Instant createdAt) {
        this.id = id;
        this.seedUrl = seedUrl;
        this.maxDepth = maxDepth;
        this.maxPages = maxPages;
        this.status = status;
        this.pagesCrawled = pagesCrawled;
        this.createdAt = createdAt;
    }

    public static CrawlJobResponse fromEntity(CrawlJob job) {
        return new CrawlJobResponse(
                job.getId(),
                job.getSeedUrl(),
                job.getMaxDepth(),
                job.getMaxPages(),
                job.getStatus(),
                job.getPagesCrawled(),
                job.getCreatedAt()
        );
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSeedUrl() {
        return seedUrl;
    }

    public void setSeedUrl(String seedUrl) {
        this.seedUrl = seedUrl;
    }

    public int getMaxDepth() {
        return maxDepth;
    }

    public void setMaxDepth(int maxDepth) {
        this.maxDepth = maxDepth;
    }

    public int getMaxPages() {
        return maxPages;
    }

    public void setMaxPages(int maxPages) {
        this.maxPages = maxPages;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getPagesCrawled() {
        return pagesCrawled;
    }

    public void setPagesCrawled(int pagesCrawled) {
        this.pagesCrawled = pagesCrawled;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}

