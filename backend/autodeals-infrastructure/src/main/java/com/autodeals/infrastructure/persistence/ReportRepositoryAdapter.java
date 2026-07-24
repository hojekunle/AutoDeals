package com.autodeals.infrastructure.persistence;

import com.autodeals.application.port.ReportRepository;
import com.autodeals.domain.entity.Report;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class ReportRepositoryAdapter implements ReportRepository {

    private final JpaReportRepository jpa;

    public ReportRepositoryAdapter(JpaReportRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Report save(Report report) {
        return jpa.save(report);
    }

    @Override
    public Optional<Report> findById(UUID id) {
        return jpa.findById(id);
    }

    @Override
    public List<Report> findByListingId(UUID listingId) {
        return jpa.findByListingId(listingId);
    }

    @Override
    public List<Report> findUnresolved() {
        return jpa.findByResolvedFalseOrderByCreatedAtDesc();
    }

    @Override
    public List<Report> findByReporterId(UUID reporterId) {
        return jpa.findByReporterId(reporterId);
    }

    @Override
    public long countUnresolved() {
        return jpa.countByResolvedFalse();
    }
}
