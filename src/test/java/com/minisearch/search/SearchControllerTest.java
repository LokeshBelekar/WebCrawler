package com.minisearch.search;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Unit tests validating search query and autocomplete suggestion REST endpoints.
@WebMvcTest(SearchController.class)
class SearchControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SearchService searchService;

    @Test
    void search_ShouldReturnRankedResultsWithSnippetAndOkStatus() throws Exception {
        SearchResultItem item = new SearchResultItem(1L, "https://example.com", "Example Page", "...example snippet...", 1.4523);
        SearchResponse mockResponse = new SearchResponse("search", 0, 10, 1, List.of(item));

        when(searchService.search("search", 0, 10)).thenReturn(mockResponse);

        mockMvc.perform(get("/api/search")
                        .param("q", "search")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.query").value("search"))
                .andExpect(jsonPath("$.totalHits").value(1))
                .andExpect(jsonPath("$.results[0].pageId").value(1))
                .andExpect(jsonPath("$.results[0].title").value("Example Page"))
                .andExpect(jsonPath("$.results[0].snippet").value("...example snippet..."))
                .andExpect(jsonPath("$.results[0].score").value(1.4523));
    }

    @Test
    void suggest_ShouldReturnListOfTopTerms() throws Exception {
        when(searchService.suggest("sea")).thenReturn(List.of("search", "searching", "server", "security", "sea"));

        mockMvc.perform(get("/api/suggest")
                        .param("prefix", "sea"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5))
                .andExpect(jsonPath("$[0]").value("search"))
                .andExpect(jsonPath("$[1]").value("searching"));
    }
}
