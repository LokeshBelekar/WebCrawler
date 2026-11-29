package com.minisearch.crawler;

// In-memory queue item representing a URL scheduled to be crawled at a specific depth.
public class CrawlItem {

    private final String url;
    private final int depth;

    public CrawlItem(String url, int depth) {
        this.url = url;
        this.depth = depth;
    }

    public String getUrl() {
        return url;
    }

    public int getDepth() {
        return depth;
    }
}

