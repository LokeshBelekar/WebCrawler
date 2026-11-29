package com.minisearch.crawler;

import org.jsoup.Jsoup;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.time.Duration;
import java.util.*;

// Component that fetches, parses, and caches robots.txt rules to ensure compliant crawling.
@Component
public class RobotsChecker {

    private static final Logger log = LoggerFactory.getLogger(RobotsChecker.class);
    private static final Duration CACHE_TTL = Duration.ofHours(1);
    private static final String REDIS_PREFIX = "robots:";
    private static final String USER_AGENT = "MiniSearchBot/1.0";
    private static final int TIMEOUT_MILLIS = 5_000;

    private final StringRedisTemplate redisTemplate;

    public RobotsChecker(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public boolean isAllowed(String rawUrl) {
        if (rawUrl == null || rawUrl.isBlank()) {
            return false;
        }

        try {
            URI uri = URI.create(rawUrl);
            String host = uri.getHost();
            if (host == null || host.isBlank()) {
                return false;
            }

            String domain = host.toLowerCase();
            Set<String> disallowedPaths = getDisallowedPaths(domain, uri.getScheme(), uri.getPort());

            String path = uri.getPath();
            if (path == null || path.isBlank()) {
                path = "/";
            }

            for (String disallowed : disallowedPaths) {
                if (path.startsWith(disallowed)) {
                    log.debug("URL {} blocked by robots.txt rule: {}", rawUrl, disallowed);
                    return false;
                }
            }
            return true;
        } catch (Exception e) {
            log.warn("Error evaluating robots.txt for {}: {}", rawUrl, e.getMessage());
            return true;
        }
    }

    public Set<String> getDisallowedPaths(String domain, String scheme, int port) {
        String redisKey = REDIS_PREFIX + domain;
        String cachedRules = redisTemplate.opsForValue().get(redisKey);

        if (cachedRules != null) {
            return parseCachedRules(cachedRules);
        }

        String robotsContent = fetchRobotsTxt(domain, scheme, port);
        Set<String> parsedRules = parseRobotsContent(robotsContent);

        String serialized = String.join("\n", parsedRules);
        redisTemplate.opsForValue().set(redisKey, serialized, CACHE_TTL);

        return parsedRules;
    }

    public Set<String> parseRobotsContent(String content) {
        Set<String> disallowedPaths = new HashSet<>();
        if (content == null || content.isBlank()) {
            return disallowedPaths;
        }

        String[] lines = content.split("\\r?\\n");
        boolean appliesToAllAgents = false;

        for (String rawLine : lines) {
            String line = stripComments(rawLine).trim();
            if (line.isEmpty()) {
                continue;
            }

            String lowerLine = line.toLowerCase();
            if (lowerLine.startsWith("user-agent:")) {
                String agent = line.substring("user-agent:".length()).trim();
                appliesToAllAgents = agent.equals("*");
            } else if (appliesToAllAgents && lowerLine.startsWith("disallow:")) {
                String path = line.substring("disallow:".length()).trim();
                if (!path.isEmpty()) {
                    disallowedPaths.add(path);
                }
            }
        }

        return disallowedPaths;
    }

    private String fetchRobotsTxt(String domain, String scheme, int port) {
        String baseScheme = (scheme != null && !scheme.isBlank()) ? scheme : "https";
        StringBuilder robotsUrl = new StringBuilder();
        robotsUrl.append(baseScheme).append("://").append(domain);
        if (port != -1 && port != 80 && port != 443) {
            robotsUrl.append(":").append(port);
        }
        robotsUrl.append("/robots.txt");

        try {
            return Jsoup.connect(robotsUrl.toString())
                    .userAgent(USER_AGENT)
                    .timeout(TIMEOUT_MILLIS)
                    .ignoreContentType(true)
                    .execute()
                    .body();
        } catch (Exception e) {
            log.debug("Could not fetch robots.txt from {}: {}", robotsUrl, e.getMessage());
            return "";
        }
    }

    private Set<String> parseCachedRules(String cached) {
        if (cached.isBlank()) {
            return Collections.emptySet();
        }
        return new HashSet<>(Arrays.asList(cached.split("\n")));
    }

    private String stripComments(String line) {
        int hashIdx = line.indexOf('#');
        return hashIdx != -1 ? line.substring(0, hashIdx) : line;
    }
}

