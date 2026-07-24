package com.autodeals.domain.entity;

import com.autodeals.domain.enums.DisputeStatus;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "disputes", indexes = {
        @Index(name = "idx_dispute_order", columnList = "order_id"),
        @Index(name = "idx_dispute_status", columnList = "status")
})
public class Dispute {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "raised_by_id", nullable = false)
    private User raisedBy;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private DisputeStatus status = DisputeStatus.OPEN;

    @Column(nullable = false, length = 2000)
    private String reason;

    @Column(length = 4000)
    private String resolutionNotes;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    private Instant resolvedAt;

    protected Dispute() {
    }

    public Dispute(Order order, User raisedBy, String reason) {
        if (order == null) {
            throw new IllegalArgumentException("Order is required");
        }
        if (raisedBy == null) {
            throw new IllegalArgumentException("RaisedBy is required");
        }
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("Reason is required");
        }
        this.order = order;
        this.raisedBy = raisedBy;
        this.reason = reason;
        order.markDisputed();
    }

    public void startReview() {
        if (status != DisputeStatus.OPEN) {
            throw new IllegalStateException("Only open disputes can move to review");
        }
        this.status = DisputeStatus.UNDER_REVIEW;
    }

    public void resolveForBuyer(String notes) {
        resolve(DisputeStatus.RESOLVED_BUYER, notes);
    }

    public void resolveForSeller(String notes) {
        resolve(DisputeStatus.RESOLVED_SELLER, notes);
    }

    public void close(String notes) {
        resolve(DisputeStatus.CLOSED, notes);
    }

    private void resolve(DisputeStatus newStatus, String notes) {
        if (status == DisputeStatus.CLOSED
                || status == DisputeStatus.RESOLVED_BUYER
                || status == DisputeStatus.RESOLVED_SELLER) {
            throw new IllegalStateException("Dispute is already resolved");
        }
        this.status = newStatus;
        this.resolutionNotes = notes;
        this.resolvedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public Order getOrder() {
        return order;
    }

    public User getRaisedBy() {
        return raisedBy;
    }

    public DisputeStatus getStatus() {
        return status;
    }

    public void setStatus(DisputeStatus status) {
        this.status = status;
    }

    public String getReason() {
        return reason;
    }

    public String getResolutionNotes() {
        return resolutionNotes;
    }

    public void setResolutionNotes(String resolutionNotes) {
        this.resolutionNotes = resolutionNotes;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getResolvedAt() {
        return resolvedAt;
    }
}
