package com.minisearch.search;

import java.util.List;

// Data transfer object representing a paginated search response with ranked results.
public class SearchResponse {

    private String query;
    private int page;
    private int size;
    private int totalHits;
    private List<SearchResultItem> results;

    public SearchResponse() {
    }

    public SearchResponse(String query, int page, int size, int totalHits, List<SearchResultItem> results) {
        this.query = query;
        this.page = page;
        this.size = size;
        this.totalHits = totalHits;
        this.results = results;
    }

    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = query;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public int getTotalHits() {
        return totalHits;
    }

    public void setTotalHits(int totalHits) {
        this.totalHits = totalHits;
    }

    public List<SearchResultItem> getResults() {
        return results;
    }

    public void setResults(List<SearchResultItem> results) {
        this.results = results;
    }

    public List<SearchResultItem> getItems() {
        return results;
    }

    public void setItems(List<SearchResultItem> items) {
        this.results = items;
    }
}

