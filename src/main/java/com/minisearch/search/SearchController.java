package com.minisearch.search;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// REST controller exposing search query and autocomplete suggestion endpoints.
@RestController
public class SearchController {

    private final SearchService searchService;

    public SearchController(SearchService searchService) {
        this.searchService = searchService;
    }

    @GetMapping("/api/search")
    public ResponseEntity<SearchResponse> search(
            @RequestParam(value = "q", defaultValue = "") String query,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        SearchResponse response = searchService.search(query, page, size);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/api/suggest")
    public ResponseEntity<List<String>> suggest(
            @RequestParam(value = "prefix", defaultValue = "") String prefix) {
        List<String> suggestions = searchService.suggest(prefix);
        return ResponseEntity.ok(suggestions);
    }
}
