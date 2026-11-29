package com.minisearch.crawler;

import org.jsoup.nodes.Document;

// Value object holding parsed content, metadata, full text, and the DOM of a fetched web page.
public class FetchedPage {

    private final String url;
    private final String title;
    private final String contentPreview;
    private final int wordCount;
    private final String text;
    private final Document document;

    public FetchedPage(String url, String title, String contentPreview, int wordCount, String text, Document document) {
        this.url = url;
        this.title = title;
        this.contentPreview = contentPreview;
        this.wordCount = wordCount;
        this.text = text;
        this.document = document;
    }

    public String getUrl() {
        return url;
    }

    public String getTitle() {
        return title;
    }

    public String getContentPreview() {
        return contentPreview;
    }

    public int getWordCount() {
        return wordCount;
    }

    public String getText() {
        return text;
    }

    public Document getDocument() {
        return document;
    }
}
