package com.minisearch.admin;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Unit tests validating GET /api/admin/dlq REST endpoint response format and HTTP status.
@WebMvcTest(AdminDlqController.class)
class AdminDlqControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AdminDlqService adminDlqService;

    @Test
    void getDlqStatus_ShouldReturn200AndDlqCounts() throws Exception {
        when(adminDlqService.getDlqStatus()).thenReturn(new DlqResponse(5L, 2L));

        mockMvc.perform(get("/api/admin/dlq")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.urlDlqCount").value(5))
                .andExpect(jsonPath("$.pageDlqCount").value(2));
    }
}
