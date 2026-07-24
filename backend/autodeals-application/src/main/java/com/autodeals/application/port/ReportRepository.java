package com.autodeals.application.port;

import com.autodeals.domain.entity.Report;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReportRepository {

    Report save(Report report);

    Optional<Report> findById(UUID id);

    List<Report> findByListingId(UUID listingId);

    List<Report> findUnresolved();

    List<Report> findByReporterId(UUID reporterId);

    long countUnresolved();
}
