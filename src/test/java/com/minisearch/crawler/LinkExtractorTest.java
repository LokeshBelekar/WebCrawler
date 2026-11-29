package com.minisearch.crawler;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

// Unit tests validating URL normalisation and link extraction rules.
class LinkExtractorTest {

    private LinkExtractor linkExtractor;

    @BeforeEach
    void setUp() {
        linkExtractor = new LinkExtractor();
    }

    @Test
    void normalize_ShouldStripFragmentAndLowercaseHost() {
        String raw = "https://EXAMPLE.COM/about/team#leadership";
        Optional<String> normalized = linkExtractor.normalize(raw);

        assertTrue(normalized.isPresent());
        assertEquals("https://example.com/about/team", normalized.get());
    }

    @Test
    void normalize_ShouldRemoveDefaultPorts() {
        Optional<String> httpWith80 = linkExtractor.normalize("http://example.com:80/docs");
        Optional<String> httpsWith443 = linkExtractor.normalize("https://example.com:443/docs");

        assertTrue(httpWith80.isPresent());
        assertEquals("http://example.com/docs", httpWith80.get());

        assertTrue(httpsWith443.isPresent());
        assertEquals("https://example.com/docs", httpsWith443.get());
    }

    @Test
    void normalize_ShouldRemoveTrailingSlashForSubPaths() {
        Optional<String> normalized = linkExtractor.normalize("https://example.com/category/books/");

        assertTrue(normalized.isPresent());
        assertEquals("https://example.com/category/books", normalized.get());
    }

    @Test
    void normalize_ShouldKeepRootSlash() {
        Optional<String> normalized = linkExtractor.normalize("https://example.com/");

        assertTrue(normalized.isPresent());
        assertEquals("https://example.com/", normalized.get());
    }

    @Test
    void normalize_ShouldRejectNonHttpProtocols() {
        assertTrue(linkExtractor.normalize("mailto:user@example.com").isEmpty());
        assertTrue(linkExtractor.normalize("javascript:void(0)").isEmpty());
        assertTrue(linkExtractor.normalize("ftp://files.example.com").isEmpty());
        assertTrue(linkExtractor.normalize("tel:+123456789").isEmpty());
    }

    @Test
    void extractLinks_ShouldExtractAndDeduplicateLinksFromHtml() {
        String html = """
                <html>
                  <body>
                    <a href="/about">About Us</a>
                    <a href="https://example.com/about#team">About Team</a>
                    <a href="https://example.com/contact/">Contact</a>
                    <a href="mailto:test@example.com">Email Us</a>
                    <a href="javascript:alert('hi')">Click</a>
                  </body>
                </html>
                """;

        Document document = Jsoup.parse(html, "https://example.com/");
        Set<String> links = linkExtractor.extractLinks(document);

        assertEquals(2, links.size());
        assertTrue(links.contains("https://example.com/about"));
        assertTrue(links.contains("https://example.com/contact"));
    }

    @Test
    void normalize_ShouldRejectUrlsExceedingMaxLength() {
        String longPath = "a".repeat(505);
        String longUrl = "https://example.com/" + longPath;
        Optional<String> normalized = linkExtractor.normalize(longUrl);

        assertTrue(normalized.isEmpty());
    }

    @Test
    void normalize_ShouldRejectUrlsWithMoreThanThreeQueryParams() {
        String urlWith4Params = "https://example.com/search?p1=1&p2=2&p3=3&p4=4";
        Optional<String> normalized4 = linkExtractor.normalize(urlWith4Params);
        assertTrue(normalized4.isEmpty());

        String urlWith3Params = "https://example.com/search?p1=1&p2=2&p3=3";
        Optional<String> normalized3 = linkExtractor.normalize(urlWith3Params);
        assertTrue(normalized3.isPresent());
        assertEquals(urlWith3Params, normalized3.get());
    }
}

