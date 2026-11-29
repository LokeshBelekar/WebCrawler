package com.minisearch.indexer;

import org.springframework.stereotype.Component;

// Component providing suffix-based stemming to normalize word forms to their root bases.
@Component
public class Stemmer {

    public String stem(String word) {
        if (word == null || word.length() <= 3) {
            return word;
        }

        String result = word.toLowerCase();
        result = step1PluralsAndVerbs(result);
        result = step2DerivationalSuffixes(result);

        return result;
    }

    private String step1PluralsAndVerbs(String word) {
        if (word.endsWith("sses")) {
            return word.substring(0, word.length() - 2);
        }
        if (word.endsWith("ies")) {
            return word.substring(0, word.length() - 2);
        }
        if (word.endsWith("ss")) {
            return word;
        }
        if ((word.endsWith("xes") || word.endsWith("shes") || word.endsWith("ches")) && word.length() > 4) {
            word = word.substring(0, word.length() - 2);
        } else if (word.endsWith("s") && word.length() > 3) {
            word = word.substring(0, word.length() - 1);
        }

        if (word.endsWith("eed") && word.length() > 4) {
            return word.substring(0, word.length() - 1);
        }
        if (word.endsWith("ed") && word.length() > 4) {
            return word.substring(0, word.length() - 2);
        }
        if (word.endsWith("ing") && word.length() > 5) {
            return word.substring(0, word.length() - 3);
        }

        return word;
    }

    private String step2DerivationalSuffixes(String word) {
        if (word.endsWith("ational") && word.length() > 7) {
            return word.substring(0, word.length() - 7) + "ate";
        }
        if (word.endsWith("tional") && word.length() > 6) {
            return word.substring(0, word.length() - 6) + "tion";
        }
        if (word.endsWith("ation") && word.length() > 6) {
            return word.substring(0, word.length() - 5) + "ate";
        }
        if (word.endsWith("izer") && word.length() > 5) {
            return word.substring(0, word.length() - 4) + "ize";
        }
        if (word.endsWith("fully") && word.length() > 6) {
            return word.substring(0, word.length() - 2);
        }
        if (word.endsWith("ness") && word.length() > 5) {
            return word.substring(0, word.length() - 4);
        }
        if (word.endsWith("ment") && word.length() > 5) {
            return word.substring(0, word.length() - 4);
        }
        if (word.endsWith("able") && word.length() > 5) {
            return word.substring(0, word.length() - 4);
        }
        if (word.endsWith("ible") && word.length() > 5) {
            return word.substring(0, word.length() - 4);
        }
        if (word.endsWith("ive") && word.length() > 4) {
            return word.substring(0, word.length() - 3);
        }
        if (word.endsWith("ly") && word.length() > 4) {
            return word.substring(0, word.length() - 2);
        }

        return word;
    }
}
