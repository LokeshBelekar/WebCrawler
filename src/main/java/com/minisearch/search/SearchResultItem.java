package com.minisearch.search;

// Data transfer object representing a single ranked search result with title, snippet, and score.
public class SearchResultItem {

    private Long pageId;
    private String url;
    private String title;
    private String snippet;
    private double score;

    public SearchResultItem() {
    }

    public SearchResultItem(Long pageId, String url, String title, String snippet, double score) {
        this.pageId = pageId;
        this.url = url;
        this.title = title;
        this.snippet = snippet;
        this.score = score;
    }

    public Long getPageId() {
        return pageId;
    }

    public void setPageId(Long pageId) {
        this.pageId = pageId;
    }

    public Long getId() {
        return pageId;
    }

    public void setId(Long id) {
        this.pageId = id;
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

    public String getSnippet() {
        return snippet;
    }

    public void setSnippet(String snippet) {
        this.snippet = snippet;
    }

    public double getScore() {
        return score;
    }

    public void setScore(double score) {
        this.score = score;
    }
}
