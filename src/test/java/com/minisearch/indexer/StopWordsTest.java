package com.minisearch.indexer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Unit tests validating the stop word identification filter.
class StopWordsTest {

    private StopWords stopWords;

    @BeforeEach
    void setUp() {
        stopWords = new StopWords();
    }

    @Test
    void isStopWord_ShouldReturnTrueForCommonGrammaticalWords() {
        assertTrue(stopWords.isStopWord("the"));
        assertTrue(stopWords.isStopWord("is"));
        assertTrue(stopWords.isStopWord("and"));
        assertTrue(stopWords.isStopWord("with"));
        assertTrue(stopWords.isStopWord("THE"));
    }

    @Test
    void isStopWord_ShouldReturnFalseForInformationBearingTerms() {
        assertFalse(stopWords.isStopWord("search"));
        assertFalse(stopWords.isStopWord("engine"));
        assertFalse(stopWords.isStopWord("crawler"));
        assertFalse(stopWords.isStopWord("minisearch"));
        assertFalse(stopWords.isStopWord("java"));
    }

    @Test
    void isStopWord_ShouldHandleNullAndBlankSafely() {
        assertFalse(stopWords.isStopWord(null));
        assertFalse(stopWords.isStopWord(""));
        assertFalse(stopWords.isStopWord("   "));
    }
}

