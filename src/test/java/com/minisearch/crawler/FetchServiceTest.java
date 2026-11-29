package com.minisearch.crawler;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

// Unit tests validating page title extraction, word counting, and content preview generation.
class FetchServiceTest {

    private FetchService fetchService;

    @BeforeEach
    void setUp() {
        fetchService = new FetchService();
    }

    @Test
    void parseDocument_ShouldExtractMetadataAccurately() {
        String html = """
                <html>
                  <head><title>MiniSearch Documentation</title></head>
                  <body>
                    <h1>Welcome</h1>
                    <p>MiniSearch is an open source search engine built from scratch.</p>
                  </body>
                </html>
                """;

        Document document = Jsoup.parse(html, "https://example.com/docs");
        FetchedPage page = fetchService.parseDocument("https://example.com/docs", document);

        assertEquals("https://example.com/docs", page.getUrl());
        assertEquals("MiniSearch Documentation", page.getTitle());
        assertTrue(page.getContentPreview().startsWith("Welcome MiniSearch is an open source"));
        assertEquals(11, page.getWordCount());
    }

    @Test
    void parseDocument_ShouldHandleEmptyBodyGracefully() {
        String html = "<html><head><title>Empty Page</title></head><body></body></html>";

        Document document = Jsoup.parse(html, "https://example.com/empty");
        FetchedPage page = fetchService.parseDocument("https://example.com/empty", document);

        assertEquals("Empty Page", page.getTitle());
        assertEquals("", page.getContentPreview());
        assertEquals(0, page.getWordCount());
    }

    @Test
    void isHtmlContentType_ShouldFilterNonHtmlContent() {
        assertTrue(fetchService.isHtmlContentType("text/html"));
        assertTrue(fetchService.isHtmlContentType("text/html; charset=UTF-8"));
        assertTrue(fetchService.isHtmlContentType("application/xhtml+xml"));

        assertFalse(fetchService.isHtmlContentType("application/pdf"));
        assertFalse(fetchService.isHtmlContentType("application/json"));
        assertFalse(fetchService.isHtmlContentType("image/jpeg"));
        assertFalse(fetchService.isHtmlContentType("video/mp4"));
    }

    @Test
    void fetch_WithUnreachableUrl_ShouldReturnEmptyOptionalWithoutCrashing() {
        Optional<FetchedPage> result = fetchService.fetch("http://invalid-domain-minisearch-99999.local");
        assertTrue(result.isEmpty());
    }
}
