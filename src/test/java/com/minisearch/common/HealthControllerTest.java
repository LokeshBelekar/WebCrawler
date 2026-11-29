package com.minisearch.common;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Unit test verifying that the health check REST endpoint returns HTTP 200 and expected status.
@WebMvcTest(HealthController.class)
@Import(HealthService.class)
class HealthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void checkHealth_ShouldReturnUpStatus() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.message").value("MiniSearch is running smoothly"))
                .andExpect(jsonPath("$.timestamp").exists());
    }
}

