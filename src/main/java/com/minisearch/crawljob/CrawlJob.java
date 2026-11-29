package com.minisearch.crawljob;

import jakarta.persistence.*;
import java.time.Instant;

// JPA entity representing a web crawling job and its configuration.
@Entity
@Table(name = "crawl_jobs")
public class CrawlJob {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "seed_url", nullable = false, length = 2048)
    private String seedUrl;

    @Column(name = "max_depth", nullable = false)
    private int maxDepth;

    @Column(name = "max_pages", nullable = false)
    private int maxPages;

    @Column(name = "status", nullable = false, length = 32)
    private String status;

    @Column(name = "pages_crawled", nullable = false)
    private int pagesCrawled;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public CrawlJob() {
    }

    public CrawlJob(String seedUrl, int maxDepth, int maxPages, String status) {
        this.seedUrl = seedUrl;
        this.maxDepth = maxDepth;
        this.maxPages = maxPages;
        this.status = status;
        this.pagesCrawled = 0;
        this.createdAt = Instant.now();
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

