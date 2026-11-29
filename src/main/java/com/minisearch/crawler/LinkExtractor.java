package com.minisearch.crawler;

import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.Set;

// Component that extracts and normalises absolute HTTP and HTTPS links from HTML documents.
@Component
public class LinkExtractor {

    public Set<String> extractLinks(Document document) {
        Set<String> normalizedLinks = new LinkedHashSet<>();
        if (document == null) {
            return normalizedLinks;
        }

        Elements anchorTags = document.select("a[href]");
        for (Element anchor : anchorTags) {
            String rawAbsoluteUrl = anchor.attr("abs:href");
            normalize(rawAbsoluteUrl).ifPresent(normalizedLinks::add);
        }

        return normalizedLinks;
    }

    public Optional<String> normalize(String rawUrl) {
        if (rawUrl == null || rawUrl.isBlank()) {
            return Optional.empty();
        }

        String cleanedUrl = stripFragment(rawUrl.trim());

        try {
            URI uri = URI.create(cleanedUrl);
            String scheme = uri.getScheme();
            String host = uri.getHost();

            if (scheme == null || host == null) {
                return Optional.empty();
            }

            scheme = scheme.toLowerCase();
            if (!scheme.equals("http") && !scheme.equals("https")) {
                return Optional.empty();
            }

            host = host.toLowerCase();

            int port = uri.getPort();
            if ((scheme.equals("http") && port == 80) || (scheme.equals("https") && port == 443)) {
                port = -1;
            }

            String path = normalizePath(uri.getPath());
            String query = uri.getRawQuery();

            if (query != null && !query.isBlank()) {
                String[] pairs = query.split("&");
                int paramCount = 0;
                for (String pair : pairs) {
                    if (!pair.isBlank()) {
                        paramCount++;
                    }
                }
                if (paramCount > CrawlerTrapGuard.MAX_QUERY_PARAMS) {
                    return Optional.empty();
                }
            }

            StringBuilder builder = new StringBuilder();
            builder.append(scheme).append("://").append(host);
            if (port != -1) {
                builder.append(":").append(port);
            }
            builder.append(path);
            if (query != null && !query.isBlank()) {
                builder.append("?").append(query);
            }

            String normalized = builder.toString();
            if (normalized.length() > CrawlerTrapGuard.MAX_URL_LENGTH) {
                return Optional.empty();
            }

            return Optional.of(normalized);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    private String stripFragment(String url) {
        int hashIndex = url.indexOf('#');
        return hashIndex != -1 ? url.substring(0, hashIndex) : url;
    }

    private String normalizePath(String path) {
        if (path == null || path.isBlank()) {
            return "/";
        }
        if (path.length() > 1 && path.endsWith("/")) {
            return path.substring(0, path.length() - 1);
        }
        return path;
    }
}

