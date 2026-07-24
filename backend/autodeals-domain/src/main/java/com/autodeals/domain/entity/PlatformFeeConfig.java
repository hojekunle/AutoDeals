package com.autodeals.domain.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "platform_fee_configs")
public class PlatformFeeConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal feePercent = new BigDecimal("2.50");

    @Column(precision = 12, scale = 2)
    private BigDecimal minFee;

    @Column(precision = 12, scale = 2)
    private BigDecimal maxFee;

    @Column(nullable = false)
    private boolean active = true;

    @Column(length = 200)
    private String description;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(nullable = false)
    private Instant updatedAt = Instant.now();

    protected PlatformFeeConfig() {
    }

    public PlatformFeeConfig(BigDecimal feePercent, BigDecimal minFee, BigDecimal maxFee) {
        if (feePercent == null || feePercent.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Fee percent must be non-negative");
        }
        if (minFee != null && maxFee != null && minFee.compareTo(maxFee) > 0) {
            throw new IllegalArgumentException("Min fee cannot exceed max fee");
        }
        this.feePercent = feePercent;
        this.minFee = minFee;
        this.maxFee = maxFee;
    }

    public void update(BigDecimal feePercent, BigDecimal minFee, BigDecimal maxFee) {
        if (feePercent == null || feePercent.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Fee percent must be non-negative");
        }
        if (minFee != null && maxFee != null && minFee.compareTo(maxFee) > 0) {
            throw new IllegalArgumentException("Min fee cannot exceed max fee");
        }
        this.feePercent = feePercent;
        this.minFee = minFee;
        this.maxFee = maxFee;
        touch();
    }

    public void activate() {
        this.active = true;
        touch();
    }

    public void deactivate() {
        this.active = false;
        touch();
    }

    private void touch() {
        this.updatedAt = Instant.now();
    }

    @PreUpdate
    void onUpdate() {
        touch();
    }

    public UUID getId() {
        return id;
    }

    public BigDecimal getFeePercent() {
        return feePercent;
    }

    public BigDecimal getMinFee() {
        return minFee;
    }

    public BigDecimal getMaxFee() {
        return maxFee;
    }

    public boolean isActive() {
        return active;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        touch();
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
