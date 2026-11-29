package com.minisearch.crawler;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

// Unit tests validating parsing, path matching, and caching of robots.txt directives.
@ExtendWith(MockitoExtension.class)
class RobotsCheckerTest {

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    private RobotsChecker robotsChecker;

    @BeforeEach
    void setUp() {
        robotsChecker = new RobotsChecker(redisTemplate);
    }

    @Test
    void parseRobotsContent_ShouldExtractDisallowRulesForWildcardAgentOnly() {
        String robotsTxt = """
                # Robots.txt for test
                User-agent: Googlebot
                Disallow: /google-only/

                User-agent: *
                Disallow: /admin
                Disallow: /private/
                Disallow:
                Allow: /public/

                User-agent: Bingbot
                Disallow: /bing-only/
                """;

        Set<String> rules = robotsChecker.parseRobotsContent(robotsTxt);

        assertEquals(2, rules.size());
        assertTrue(rules.contains("/admin"));
        assertTrue(rules.contains("/private/"));
        assertFalse(rules.contains("/google-only/"));
        assertFalse(rules.contains("/bing-only/"));
    }

    @Test
    void parseRobotsContent_WithEmptyOrBlankContent_ShouldReturnEmptySet() {
        assertTrue(robotsChecker.parseRobotsContent(null).isEmpty());
        assertTrue(robotsChecker.parseRobotsContent("").isEmpty());
        assertTrue(robotsChecker.parseRobotsContent("   ").isEmpty());
    }

    @Test
    void isAllowed_ShouldBlockDisallowedPathsUsingCachedRules() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("robots:example.com")).thenReturn("/admin\n/private/");

        assertFalse(robotsChecker.isAllowed("https://example.com/admin/settings"));
        assertFalse(robotsChecker.isAllowed("https://example.com/private/user-data"));
        assertTrue(robotsChecker.isAllowed("https://example.com/public/articles"));
        assertTrue(robotsChecker.isAllowed("https://example.com/"));
    }
}

