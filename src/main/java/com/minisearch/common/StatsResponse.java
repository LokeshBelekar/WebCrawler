package com.minisearch.common;

import java.util.LinkedHashMap;
import java.util.Map;

// Data transfer object exposing operational metrics including total pages, total indexed terms, queue sizes, and top terms.
public class StatsResponse {

    private long totalPages;
    private long totalTerms;
    private int urlQueueSize;
    private int pageQueueSize;
    private Map<String, Long> topTerms = new LinkedHashMap<>();

    public StatsResponse() {
    }

    public StatsResponse(long totalPages, long totalTerms, int urlQueueSize, int pageQueueSize) {
        this(totalPages, totalTerms, urlQueueSize, pageQueueSize, new LinkedHashMap<>());
    }

    public StatsResponse(long totalPages, long totalTerms, int urlQueueSize, int pageQueueSize, Map<String, Long> topTerms) {
        this.totalPages = totalPages;
        this.totalTerms = totalTerms;
        this.urlQueueSize = urlQueueSize;
        this.pageQueueSize = pageQueueSize;
        this.topTerms = topTerms != null ? topTerms : new LinkedHashMap<>();
    }

    public long getTotalPages() {
        return totalPages;
    }

    public void setTotalPages(long totalPages) {
        this.totalPages = totalPages;
    }

    public long getTotalTerms() {
        return totalTerms;
    }

    public void setTotalTerms(long totalTerms) {
        this.totalTerms = totalTerms;
    }

    public int getUrlQueueSize() {
        return urlQueueSize;
    }

    public void setUrlQueueSize(int urlQueueSize) {
        this.urlQueueSize = urlQueueSize;
    }

    public int getPageQueueSize() {
        return pageQueueSize;
    }

    public void setPageQueueSize(int pageQueueSize) {
        this.pageQueueSize = pageQueueSize;
    }

    public Map<String, Long> getTopTerms() {
        return topTerms;
    }

    public void setTopTerms(Map<String, Long> topTerms) {
        this.topTerms = topTerms;
    }
}
