package com.minisearch.search;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Unit tests validating snippet window extraction, word boundary adjustments, and query-term targeting.
class SnippetBuilderTest {

    private SnippetBuilder snippetBuilder;

    @BeforeEach
    void setUp() {
        snippetBuilder = new SnippetBuilder();
    }

    @Test
    void buildSnippet_WhenTextIsShort_ShouldReturnCleanedTextAsIs() {
        String shortText = "Short text example.";
        String snippet = snippetBuilder.buildSnippet(shortText, List.of("text"));

        assertEquals("Short text example.", snippet);
    }

    @Test
    void buildSnippet_WhenTermIsFoundInMiddle_ShouldCenterAroundTerm() {
        String longText = "The history of computing is full of interesting breakthroughs. "
                + "A distributed web crawler traverses millions of links across the internet using queues. "
                + "Search engines index the retrieved content and serve queries via high performance inverted indexes.";

        String snippet = snippetBuilder.buildSnippet(longText, List.of("crawler"));

        assertTrue(snippet.toLowerCase().contains("crawler"));
        assertTrue(snippet.startsWith("..."));
        assertTrue(snippet.endsWith("..."));
        assertTrue(snippet.length() <= 170); // 150 chars + ellipsis and boundary padding
    }

    @Test
    void buildSnippet_WhenNoTermMatches_ShouldReturnFirstWindow() {
        String longText = "Alphabetical cataloging was once the primary method for finding library documents before digital search. "
                + "Today distributed information systems process terabytes of data daily.";

        String snippet = snippetBuilder.buildSnippet(longText, List.of("nonexistent"));

        assertTrue(snippet.startsWith("Alphabetical cataloging"));
        assertTrue(snippet.endsWith("..."));
    }
}
