package com.autodeals.domain.entity;

import com.autodeals.domain.enums.ReportReason;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "reports", indexes = {
        @Index(name = "idx_report_listing", columnList = "listing_id"),
        @Index(name = "idx_report_resolved", columnList = "resolved")
})
public class Report {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reporter_id", nullable = false)
    private User reporter;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "listing_id", nullable = false)
    private VehicleListing listing;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ReportReason reason;

    @Column(length = 2000)
    private String details;

    @Column(nullable = false)
    private boolean resolved = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resolved_by_id")
    private User resolvedBy;

    private Instant resolvedAt;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected Report() {
    }

    public Report(User reporter, VehicleListing listing, ReportReason reason, String details) {
        if (reporter == null) {
            throw new IllegalArgumentException("Reporter is required");
        }
        if (listing == null) {
            throw new IllegalArgumentException("Listing is required");
        }
        if (reason == null) {
            throw new IllegalArgumentException("Reason is required");
        }
        this.reporter = reporter;
        this.listing = listing;
        this.reason = reason;
        this.details = details;
    }

    public void resolve(User admin) {
        if (admin == null) {
            throw new IllegalArgumentException("Admin is required to resolve a report");
        }
        this.resolved = true;
        this.resolvedBy = admin;
        this.resolvedAt = Instant.now();
    }

    public void reopen() {
        this.resolved = false;
        this.resolvedBy = null;
        this.resolvedAt = null;
    }

    public UUID getId() {
        return id;
    }

    public User getReporter() {
        return reporter;
    }

    public VehicleListing getListing() {
        return listing;
    }

    public ReportReason getReason() {
        return reason;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public boolean isResolved() {
        return resolved;
    }

    public User getResolvedBy() {
        return resolvedBy;
    }

    public Instant getResolvedAt() {
        return resolvedAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
