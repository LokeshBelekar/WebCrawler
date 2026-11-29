package com.minisearch.search;

import org.springframework.stereotype.Component;

// Component calculating BM25 relevance scores and Inverse Document Frequency (IDF) for document ranking.
@Component
public class Bm25Scorer {

    // Term saturation parameter: controls how quickly term frequency saturates. Standard default is 1.2.
    public static final double K1 = 1.2;

    // Length normalization parameter: controls the degree of document length penalization. Standard default is 0.75.
    public static final double B = 0.75;

    /**
     * BM25 Formula:
     * score(D, Q) = sum over query terms t of:
     *   IDF(t) * [ (tf * (k1 + 1)) / (tf + k1 * (1 - b + b * (docLength / avgDocLength))) ]
     *
     * where:
     *   k1 = 1.2
     *   b = 0.75
     *   IDF(t) = ln( 1 + (N - n + 0.5) / (n + 0.5) )
     *   N = total number of documents in the corpus (stats:docCount)
     *   n = number of documents containing term t (size of idx:{term})
     *   tf = term frequency of t in document D
     *   docLength = word count of document D (doclen:{pageId})
     *   avgDocLength = average document length in the corpus (stats:totalLength / stats:docCount)
     */
    public double scoreTerm(int tf, int docLength, double avgDocLength, int totalDocs, int docsWithTerm) {
        if (tf <= 0 || totalDocs <= 0 || docsWithTerm <= 0) {
            return 0.0;
        }

        double idf = calculateIdf(totalDocs, docsWithTerm);

        // Prevent division by zero if average document length is zero
        double safeAvgDocLength = avgDocLength > 0 ? avgDocLength : 1.0;
        double lengthRatio = docLength / safeAvgDocLength;

        // Numerator: tf * (k1 + 1)
        double numerator = tf * (K1 + 1.0);

        // Denominator: tf + k1 * (1 - b + b * (docLength / avgDocLength))
        double denominator = tf + K1 * (1.0 - B + (B * lengthRatio));

        return idf * (numerator / denominator);
    }

    /**
     * IDF = ln( 1 + (N - n + 0.5) / (n + 0.5) )
     */
    public double calculateIdf(int totalDocs, int docsWithTerm) {
        if (totalDocs <= 0 || docsWithTerm <= 0) {
            return 0.0;
        }
        double numerator = totalDocs - docsWithTerm + 0.5;
        double denominator = docsWithTerm + 0.5;
        return Math.log(1.0 + (numerator / denominator));
    }
}

