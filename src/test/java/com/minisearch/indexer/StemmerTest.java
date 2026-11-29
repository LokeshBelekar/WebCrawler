package com.minisearch.indexer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

// Unit tests validating suffix reduction rules across plurals, verbs, and derivational suffixes.
class StemmerTest {

    private Stemmer stemmer;

    @BeforeEach
    void setUp() {
        stemmer = new Stemmer();
    }

    @Test
    void stem_PluralsAndSibilants() {
        assertEquals("class", stemmer.stem("classes"));
        assertEquals("cherri", stemmer.stem("cherries"));
        assertEquals("fox", stemmer.stem("foxes"));
        assertEquals("dish", stemmer.stem("dishes"));
        assertEquals("watch", stemmer.stem("watches"));
        assertEquals("cat", stemmer.stem("cats"));
        assertEquals("grass", stemmer.stem("grass"));
    }

    @Test
    void stem_VerbEndings() {
        assertEquals("jump", stemmer.stem("jumped"));
        assertEquals("walk", stemmer.stem("walking"));
        assertEquals("crawl", stemmer.stem("crawling"));
        assertEquals("agree", stemmer.stem("agreed"));
    }

    @Test
    void stem_DerivationalSuffixes() {
        assertEquals("relate", stemmer.stem("relational"));
        assertEquals("dark", stemmer.stem("darkness"));
        assertEquals("move", stemmer.stem("movement"));
        assertEquals("adapt", stemmer.stem("adaptable"));
        assertEquals("quick", stemmer.stem("quickly"));
    }

    @Test
    void stem_ShortWordsShouldRemainUnchanged() {
        assertEquals("it", stemmer.stem("it"));
        assertEquals("cat", stemmer.stem("cat"));
        assertEquals("run", stemmer.stem("run"));
        assertNull(stemmer.stem(null));
    }
}
