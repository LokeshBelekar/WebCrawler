package com.minisearch.page;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

// Spring Data JPA repository for managing Page persistence operations.
@Repository
public interface PageRepository extends JpaRepository<Page, Long> {

    List<Page> findByJobId(Long jobId);
}

