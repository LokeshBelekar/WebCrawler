package com.minisearch.page;

import jakarta.persistence.*;
import java.time.Instant;

// JPA entity representing a web page retrieved and stored during a crawl.
@Entity
@Table(name = "pages")
public class Page {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "job_id", nullable = false)
    private Long jobId;

    @Column(name = "url", nullable = false, length = 2048)
    private String url;

    @Column(name = "title", length = 512)
    private String title;

    @Column(name = "content_preview", columnDefinition = "TEXT")
    private String contentPreview;

    @Column(name = "word_count", nullable = false)
    private int wordCount;

    @Column(name = "depth", nullable = false)
    private int depth;

    @Column(name = "crawled_at", nullable = false)
    private Instant crawledAt;

    public Page() {
    }

    public Page(Long jobId, String url, String title, String contentPreview, int wordCount, int depth) {
        this.jobId = jobId;
        this.url = url;
        this.title = title;
        this.contentPreview = contentPreview;
        this.wordCount = wordCount;
        this.depth = depth;
        this.crawledAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContentPreview() {
        return contentPreview;
    }

    public void setContentPreview(String contentPreview) {
        this.contentPreview = contentPreview;
    }

    public int getWordCount() {
        return wordCount;
    }

    public void setWordCount(int wordCount) {
        this.wordCount = wordCount;
    }

    public int getDepth() {
        return depth;
    }

    public void setDepth(int depth) {
        this.depth = depth;
    }

    public Instant getCrawledAt() {
        return crawledAt;
    }

    public void setCrawledAt(Instant crawledAt) {
        this.crawledAt = crawledAt;
    }
}

