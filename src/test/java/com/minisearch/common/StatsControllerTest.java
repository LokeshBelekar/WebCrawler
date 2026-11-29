package com.minisearch.common;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Unit tests validating the system statistics REST endpoint.
@WebMvcTest(StatsController.class)
class StatsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StatsService statsService;

    @Test
    void getStats_ShouldReturnOkWithAggregatedMetrics() throws Exception {
        StatsResponse response = new StatsResponse(100L, 2500L, 5, 2);
        when(statsService.getStats()).thenReturn(response);

        mockMvc.perform(get("/api/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalPages").value(100))
                .andExpect(jsonPath("$.totalTerms").value(2500))
                .andExpect(jsonPath("$.urlQueueSize").value(5))
                .andExpect(jsonPath("$.pageQueueSize").value(2));
    }
}
