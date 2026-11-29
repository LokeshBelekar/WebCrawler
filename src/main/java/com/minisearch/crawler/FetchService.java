package com.minisearch.crawler;

import org.jsoup.Connection;
import org.jsoup.HttpStatusException;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.SocketTimeoutException;
import java.util.Optional;

// Service that retrieves web pages over HTTP using Jsoup, filtering for HTML content.
@Service
public class FetchService {

    private static final Logger log = LoggerFactory.getLogger(FetchService.class);
    private static final String USER_AGENT = "MiniSearchBot/1.0 (+http://minisearch.local/bot)";
    private static final int TIMEOUT_MILLIS = 10_000;
    private static final int MAX_BODY_SIZE_BYTES = 2 * 1024 * 1024;
    private static final int PREVIEW_MAX_LENGTH = 250;

    public Optional<FetchedPage> fetch(String url) {
        try {
            Connection.Response response = Jsoup.connect(url)
                    .userAgent(USER_AGENT)
                    .timeout(TIMEOUT_MILLIS)
                    .maxBodySize(MAX_BODY_SIZE_BYTES)
                    .followRedirects(true)
                    .execute();

            String contentType = response.contentType();
            if (contentType == null || !isHtmlContentType(contentType)) {
                log.debug("Skipping non-HTML content: {} at {}", contentType, url);
                return Optional.empty();
            }

            Document document = response.parse();
            return Optional.of(parseDocument(url, document));
        } catch (HttpStatusException e) {
            log.warn("HTTP {} status encountered for {}: {}", e.getStatusCode(), url, e.getMessage());
            return Optional.empty();
        } catch (SocketTimeoutException e) {
            log.warn("Socket timeout encountered for {}: {}", url, e.getMessage());
            return Optional.empty();
        } catch (IOException e) {
            log.warn("I/O error fetching {}: {}", url, e.getMessage());
            return Optional.empty();
        } catch (Exception e) {
            log.error("Unexpected error fetching {}: {}", url, e.getMessage());
            return Optional.empty();
        }
    }

    public boolean isHtmlContentType(String contentType) {
        String lower = contentType.toLowerCase();
        return lower.contains("text/html") || lower.contains("application/xhtml+xml");
    }

    public FetchedPage parseDocument(String url, Document document) {
        String title = document.title();
        String bodyText = document.body() != null ? document.body().text() : "";

        String preview = buildContentPreview(bodyText);
        int wordCount = calculateWordCount(bodyText);

        return new FetchedPage(url, title, preview, wordCount, bodyText, document);
    }

    private String buildContentPreview(String text) {
        if (text == null || text.isBlank()) {
            return "";
        }
        if (text.length() <= PREVIEW_MAX_LENGTH) {
            return text;
        }
        return text.substring(0, PREVIEW_MAX_LENGTH) + "...";
    }

    private int calculateWordCount(String text) {
        if (text == null || text.isBlank()) {
            return 0;
        }
        return text.trim().split("\\s+").length;
    }
}

