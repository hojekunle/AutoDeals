package com.autodeals.infrastructure.persistence;

import com.autodeals.domain.entity.Report;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JpaReportRepository extends JpaRepository<Report, UUID> {

    List<Report> findByListingId(UUID listingId);

    List<Report> findByResolvedFalseOrderByCreatedAtDesc();

    List<Report> findByReporterId(UUID reporterId);

    long countByResolvedFalse();
}
