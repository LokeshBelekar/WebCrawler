package com.minisearch.common;

import java.io.Serializable;

// Message payload representing a crawled page whose text is queued for downstream indexing.
public class PageMessage implements Serializable {

    private Long pageId;
    private String text;

    public PageMessage() {
    }

    public PageMessage(Long pageId, String text) {
        this.pageId = pageId;
        this.text = text;
    }

    public Long getPageId() {
        return pageId;
    }

    public void setPageId(Long pageId) {
        this.pageId = pageId;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    @Override
    public String toString() {
        return "PageMessage{pageId=" + pageId + ", textLength=" + (text != null ? text.length() : 0) + '}';
    }
}

