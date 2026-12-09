package com.flatmate.repository;

import com.flatmate.model.Report;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReportRepository extends JpaRepository<Report, Long> {

    List<Report> findByResolvedFalseOrderByCreatedAtDesc();
    boolean existsByReporterIdAndListingId(Long reporterId, Long listingId);
}

