package com.minisearch.search;

import org.springframework.stereotype.Component;

import java.util.List;

// Component that extracts a contextual text snippet of approximately 150 characters around the first matched query term.
@Component
public class SnippetBuilder {

    private static final int TARGET_SNIPPET_LENGTH = 150;
    private static final int PREFIX_MARGIN = 50;

    public String buildSnippet(String pageText, List<String> queryTerms) {
        if (pageText == null || pageText.isBlank()) {
            return "";
        }

        String cleanedText = pageText.replaceAll("\\s+", " ").trim();
        if (cleanedText.length() <= TARGET_SNIPPET_LENGTH) {
            return cleanedText;
        }

        if (queryTerms == null || queryTerms.isEmpty()) {
            return cleanedText.substring(0, TARGET_SNIPPET_LENGTH) + "...";
        }

        int firstMatchIndex = findFirstMatch(cleanedText, queryTerms);
        if (firstMatchIndex == -1) {
            return cleanedText.substring(0, TARGET_SNIPPET_LENGTH) + "...";
        }

        int startIndex = Math.max(0, firstMatchIndex - PREFIX_MARGIN);
        int endIndex = Math.min(cleanedText.length(), startIndex + TARGET_SNIPPET_LENGTH);

        if (endIndex - startIndex < TARGET_SNIPPET_LENGTH && startIndex > 0) {
            startIndex = Math.max(0, endIndex - TARGET_SNIPPET_LENGTH);
        }

        // Adjust to word boundaries if possible
        if (startIndex > 0) {
            int nextSpace = cleanedText.indexOf(' ', startIndex);
            if (nextSpace != -1 && nextSpace < firstMatchIndex) {
                startIndex = nextSpace + 1;
            }
        }
        if (endIndex < cleanedText.length()) {
            int lastSpace = cleanedText.lastIndexOf(' ', endIndex);
            if (lastSpace > firstMatchIndex) {
                endIndex = lastSpace;
            }
        }

        String snippet = cleanedText.substring(startIndex, endIndex).trim();
        StringBuilder result = new StringBuilder();
        if (startIndex > 0) {
            result.append("...");
        }
        result.append(snippet);
        if (endIndex < cleanedText.length()) {
            result.append("...");
        }

        return result.toString();
    }

    private int findFirstMatch(String text, List<String> queryTerms) {
        String lowerText = text.toLowerCase();
        int bestIndex = -1;

        for (String term : queryTerms) {
            if (term == null || term.isBlank()) {
                continue;
            }
            int index = lowerText.indexOf(term.toLowerCase());
            if (index != -1 && (bestIndex == -1 || index < bestIndex)) {
                bestIndex = index;
            }
        }

        return bestIndex;
    }
}
