package com.minisearch.common;

import java.io.Serializable;

// Message payload representing a URL queued for crawling with its associated depth and job ID.
public class UrlMessage implements Serializable {

    private Long jobId;
    private String url;
    private int depth;

    public UrlMessage() {
    }

    public UrlMessage(Long jobId, String url, int depth) {
        this.jobId = jobId;
        this.url = url;
        this.depth = depth;
    }

    public Long getJobId() {
        return jobId;
    }

    public void setJobId(Long jobId) {
        this.jobId = jobId;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public int getDepth() {
        return depth;
    }

    public void setDepth(int depth) {
        this.depth = depth;
    }

    @Override
    public String toString() {
        return "UrlMessage{jobId=" + jobId + ", url='" + url + '\'' + ", depth=" + depth + '}';
    }
}

