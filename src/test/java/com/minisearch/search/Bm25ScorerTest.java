package com.minisearch.search;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

// Unit tests validating BM25 scoring formulas, length normalization, and term frequency scaling.
class Bm25ScorerTest {

    private Bm25Scorer scorer;

    @BeforeEach
    void setUp() {
        scorer = new Bm25Scorer();
    }

    @Test
    void scoreTerm_HigherTermFrequencyShouldScoreHigher() {
        int totalDocs = 10;
        int docsWithTerm = 3;
        double avgDocLength = 50.0;
        int docLength = 50;

        double scoreTf1 = scorer.scoreTerm(1, docLength, avgDocLength, totalDocs, docsWithTerm);
        double scoreTf3 = scorer.scoreTerm(3, docLength, avgDocLength, totalDocs, docsWithTerm);

        assertTrue(scoreTf3 > scoreTf1, "Document with higher term frequency must score higher");
    }

    @Test
    void scoreTerm_ShorterDocumentWithSameTfShouldScoreHigherDueToLengthNormalization() {
        int totalDocs = 10;
        int docsWithTerm = 3;
        double avgDocLength = 50.0;
        int tf = 2;

        int shortDocLength = 20;
        int longDocLength = 100;

        double scoreShortDoc = scorer.scoreTerm(tf, shortDocLength, avgDocLength, totalDocs, docsWithTerm);
        double scoreLongDoc = scorer.scoreTerm(tf, longDocLength, avgDocLength, totalDocs, docsWithTerm);

        assertTrue(scoreShortDoc > scoreLongDoc,
                "Shorter document should score higher than a long document with equal term frequency");
    }

    @Test
    void calculateIdf_RarerTermShouldHaveHigherInverseDocumentFrequency() {
        int totalDocs = 100;

        double idfRare = scorer.calculateIdf(totalDocs, 2);      // term appears in only 2 docs
        double idfCommon = scorer.calculateIdf(totalDocs, 80);   // term appears in 80 docs

        assertTrue(idfRare > idfCommon, "Rarer term must have a strictly higher IDF than a common term");
    }
}

