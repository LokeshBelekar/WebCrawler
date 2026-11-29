package com.minisearch.indexer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Unit tests validating alphanumeric tokenization and lowercase normalization.
class TokenizerTest {

    private Tokenizer tokenizer;

    @BeforeEach
    void setUp() {
        tokenizer = new Tokenizer();
    }

    @Test
    void tokenize_ShouldLowercaseAndSplitOnNonAlphanumerics() {
        String text = "MiniSearch: A distributed Web Crawler & Search Engine built with Java 17!";
        List<String> tokens = tokenizer.tokenize(text);

        List<String> expected = List.of(
                "minisearch", "a", "distributed", "web", "crawler", "search", "engine", "built", "with", "java", "17"
        );
        assertEquals(expected, tokens);
    }

    @Test
    void tokenize_WithPunctuationAndExtraSpaces_ShouldFilterEmptyTokens() {
        String text = "  ...foo---bar___baz123!!!  ";
        List<String> tokens = tokenizer.tokenize(text);

        assertEquals(List.of("foo", "bar", "baz123"), tokens);
    }

    @Test
    void tokenize_WithNullOrBlankText_ShouldReturnEmptyList() {
        assertTrue(tokenizer.tokenize(null).isEmpty());
        assertTrue(tokenizer.tokenize("").isEmpty());
        assertTrue(tokenizer.tokenize("   ").isEmpty());
        assertTrue(tokenizer.tokenize("!@#$%^&*()").isEmpty());
    }
}

