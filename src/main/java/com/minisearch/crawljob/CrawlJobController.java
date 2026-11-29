package com.minisearch.crawljob;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// REST controller exposing endpoints for starting, inspecting, and listing crawl jobs.
@RestController
@RequestMapping("/api/crawl-jobs")
public class CrawlJobController {

    private final CrawlJobService crawlJobService;

    public CrawlJobController(CrawlJobService crawlJobService) {
        this.crawlJobService = crawlJobService;
    }

    @PostMapping
    public ResponseEntity<CrawlJobResponse> createJob(@Valid @RequestBody CreateCrawlJobRequest request) {
        CrawlJobResponse response = crawlJobService.createJob(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CrawlJobResponse> getJob(@PathVariable Long id) {
        CrawlJobResponse response = crawlJobService.getJobById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<CrawlJobResponse>> getAllJobs() {
        List<CrawlJobResponse> jobs = crawlJobService.getAllJobs();
        return ResponseEntity.ok(jobs);
    }
}
