package com.minisearch.indexer;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Component that splits raw text into lowercased alphanumeric tokens.
@Component
public class Tokenizer {

    public List<String> tokenize(String text) {
        if (text == null || text.isBlank()) {
            return Collections.emptyList();
        }

        String lowercased = text.toLowerCase();
        String[] parts = lowercased.split("[^a-z0-9]+");

        List<String> tokens = new ArrayList<>();
        for (String part : parts) {
            if (!part.isBlank()) {
                tokens.add(part);
            }
        }

        return tokens;
    }
}

