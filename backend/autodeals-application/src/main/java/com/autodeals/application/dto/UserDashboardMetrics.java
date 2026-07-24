package com.autodeals.application.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class UserDashboardMetrics {

    private UUID userId;
    private long activeListings;
    private long soldListings;
    private long totalViews;
    private long activeBids;
    private long winningBids;
    private long openOrders;
    private BigDecimal totalSpent = BigDecimal.ZERO;
    private BigDecimal totalEarned = BigDecimal.ZERO;
    private List<TimeSeriesPoint> viewsOverTime = new ArrayList<>();

    public UserDashboardMetrics() {
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public long getActiveListings() {
        return activeListings;
    }

    public void setActiveListings(long activeListings) {
        this.activeListings = activeListings;
    }

    public long getSoldListings() {
        return soldListings;
    }

    public void setSoldListings(long soldListings) {
        this.soldListings = soldListings;
    }

    public long getTotalViews() {
        return totalViews;
    }

    public void setTotalViews(long totalViews) {
        this.totalViews = totalViews;
    }

    public long getActiveBids() {
        return activeBids;
    }

    public void setActiveBids(long activeBids) {
        this.activeBids = activeBids;
    }

    public long getWinningBids() {
        return winningBids;
    }

    public void setWinningBids(long winningBids) {
        this.winningBids = winningBids;
    }

    public long getOpenOrders() {
        return openOrders;
    }

    public void setOpenOrders(long openOrders) {
        this.openOrders = openOrders;
    }

    public BigDecimal getTotalSpent() {
        return totalSpent;
    }

    public void setTotalSpent(BigDecimal totalSpent) {
        this.totalSpent = totalSpent;
    }

    public BigDecimal getTotalEarned() {
        return totalEarned;
    }

    public void setTotalEarned(BigDecimal totalEarned) {
        this.totalEarned = totalEarned;
    }

    public List<TimeSeriesPoint> getViewsOverTime() {
        return viewsOverTime;
    }

    public void setViewsOverTime(List<TimeSeriesPoint> viewsOverTime) {
        this.viewsOverTime = viewsOverTime != null ? viewsOverTime : new ArrayList<>();
    }
}
