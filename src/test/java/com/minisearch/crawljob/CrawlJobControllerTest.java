package com.minisearch.crawljob;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.minisearch.common.GlobalExceptionHandler;
import com.minisearch.common.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Unit tests validating CrawlJobController endpoints and HTTP response codes.
@WebMvcTest(CrawlJobController.class)
@Import(GlobalExceptionHandler.class)
class CrawlJobControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CrawlJobService crawlJobService;

    @Test
    void createJob_ShouldReturnCreatedWithJobDetails() throws Exception {
        CreateCrawlJobRequest request = new CreateCrawlJobRequest("https://example.com", 2, 10);
        CrawlJobResponse response = new CrawlJobResponse(1L, "https://example.com", 2, 10, "SUBMITTED", 0, Instant.now());

        when(crawlJobService.createJob(any(CreateCrawlJobRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/crawl-jobs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.seedUrl").value("https://example.com"))
                .andExpect(jsonPath("$.status").value("SUBMITTED"));
    }

    @Test
    void createJob_WithBlankSeedUrl_ShouldReturnBadRequest() throws Exception {
        CreateCrawlJobRequest request = new CreateCrawlJobRequest("", 2, 10);

        mockMvc.perform(post("/api/crawl-jobs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void getJob_ShouldReturnJobWhenFound() throws Exception {
        CrawlJobResponse response = new CrawlJobResponse(1L, "https://example.com", 2, 10, "COMPLETED", 5, Instant.now());

        when(crawlJobService.getJobById(1L)).thenReturn(response);

        mockMvc.perform(get("/api/crawl-jobs/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.pagesCrawled").value(5));
    }

    @Test
    void getJob_WhenNotFound_ShouldReturnNotFoundStatus() throws Exception {
        when(crawlJobService.getJobById(999L)).thenThrow(new ResourceNotFoundException("Crawl job with id 999 not found"));

        mockMvc.perform(get("/api/crawl-jobs/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Crawl job with id 999 not found"));
    }

    @Test
    void getAllJobs_ShouldReturnListOfJobs() throws Exception {
        CrawlJobResponse job1 = new CrawlJobResponse(1L, "https://example.com", 2, 10, "COMPLETED", 5, Instant.now());
        CrawlJobResponse job2 = new CrawlJobResponse(2L, "https://example.org", 1, 5, "RUNNING", 1, Instant.now());

        when(crawlJobService.getAllJobs()).thenReturn(List.of(job2, job1));

        mockMvc.perform(get("/api/crawl-jobs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(2))
                .andExpect(jsonPath("$[1].id").value(1));
    }
}
