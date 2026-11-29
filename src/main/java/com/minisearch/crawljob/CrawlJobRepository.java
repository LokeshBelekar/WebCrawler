package com.minisearch.crawljob;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

// Spring Data JPA repository for managing CrawlJob persistence operations.
@Repository
public interface CrawlJobRepository extends JpaRepository<CrawlJob, Long> {

    List<CrawlJob> findAllByOrderByIdDesc();
}
