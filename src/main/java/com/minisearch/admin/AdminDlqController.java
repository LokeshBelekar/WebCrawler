package com.minisearch.admin;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// REST controller exposing administrative endpoints for dead-letter queues.
@RestController
@RequestMapping("/api/admin")
public class AdminDlqController {

    private final AdminDlqService adminDlqService;

    public AdminDlqController(AdminDlqService adminDlqService) {
        this.adminDlqService = adminDlqService;
    }

    @GetMapping("/dlq")
    public ResponseEntity<DlqResponse> getDlqStatus() {
        return ResponseEntity.ok(adminDlqService.getDlqStatus());
    }
}
