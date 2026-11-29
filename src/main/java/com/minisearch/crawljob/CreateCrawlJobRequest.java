package com.minisearch.crawljob;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

// Data transfer object representing a request to start a new web crawl job.
public class CreateCrawlJobRequest {

    @NotBlank(message = "seedUrl must not be blank")
    private String seedUrl;

    @Min(value = 0, message = "maxDepth must be greater than or equal to 0")
    private int maxDepth = 2;

    @Min(value = 1, message = "maxPages must be at least 1")
    private int maxPages = 50;

    public CreateCrawlJobRequest() {
    }

    public CreateCrawlJobRequest(String seedUrl, int maxDepth, int maxPages) {
        this.seedUrl = seedUrl;
        this.maxDepth = maxDepth;
        this.maxPages = maxPages;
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
}

