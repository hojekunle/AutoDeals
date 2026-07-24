package com.autodeals.application.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class AdminDashboardMetrics {

    private BigDecimal mrr = BigDecimal.ZERO;
    private long totalUsers;
    private long newUsersThisMonth;
    private double userGrowthPercent;
    private long totalListings;
    private long newListingsThisWeek;
    private double listingVelocity;
    private long totalBids;
    private long convertedBids;
    private double bidConversionRate;
    private long openReports;
    private long openDisputes;
    private BigDecimal grossMerchandiseValue = BigDecimal.ZERO;
    private BigDecimal platformRevenue = BigDecimal.ZERO;
    private List<TimeSeriesPoint> viewsOverTime = new ArrayList<>();
    private List<TimeSeriesPoint> userGrowthOverTime = new ArrayList<>();
    private List<TimeSeriesPoint> revenueOverTime = new ArrayList<>();

    public AdminDashboardMetrics() {
    }

    public BigDecimal getMrr() {
        return mrr;
    }

    public void setMrr(BigDecimal mrr) {
        this.mrr = mrr;
    }

    public long getTotalUsers() {
        return totalUsers;
    }

    public void setTotalUsers(long totalUsers) {
        this.totalUsers = totalUsers;
    }

    public long getNewUsersThisMonth() {
        return newUsersThisMonth;
    }

    public void setNewUsersThisMonth(long newUsersThisMonth) {
        this.newUsersThisMonth = newUsersThisMonth;
    }

    public double getUserGrowthPercent() {
        return userGrowthPercent;
    }

    public void setUserGrowthPercent(double userGrowthPercent) {
        this.userGrowthPercent = userGrowthPercent;
    }

    public long getTotalListings() {
        return totalListings;
    }

    public void setTotalListings(long totalListings) {
        this.totalListings = totalListings;
    }

    public long getNewListingsThisWeek() {
        return newListingsThisWeek;
    }

    public void setNewListingsThisWeek(long newListingsThisWeek) {
        this.newListingsThisWeek = newListingsThisWeek;
    }

    public double getListingVelocity() {
        return listingVelocity;
    }

    public void setListingVelocity(double listingVelocity) {
        this.listingVelocity = listingVelocity;
    }

    public long getTotalBids() {
        return totalBids;
    }

    public void setTotalBids(long totalBids) {
        this.totalBids = totalBids;
    }

    public long getConvertedBids() {
        return convertedBids;
    }

    public void setConvertedBids(long convertedBids) {
        this.convertedBids = convertedBids;
    }

    public double getBidConversionRate() {
        return bidConversionRate;
    }

    public void setBidConversionRate(double bidConversionRate) {
        this.bidConversionRate = bidConversionRate;
    }

    public long getOpenReports() {
        return openReports;
    }

    public void setOpenReports(long openReports) {
        this.openReports = openReports;
    }

    public long getOpenDisputes() {
        return openDisputes;
    }

    public void setOpenDisputes(long openDisputes) {
        this.openDisputes = openDisputes;
    }

    public BigDecimal getGrossMerchandiseValue() {
        return grossMerchandiseValue;
    }

    public void setGrossMerchandiseValue(BigDecimal grossMerchandiseValue) {
        this.grossMerchandiseValue = grossMerchandiseValue;
    }

    public BigDecimal getPlatformRevenue() {
        return platformRevenue;
    }

    public void setPlatformRevenue(BigDecimal platformRevenue) {
        this.platformRevenue = platformRevenue;
    }

    public List<TimeSeriesPoint> getViewsOverTime() {
        return viewsOverTime;
    }

    public void setViewsOverTime(List<TimeSeriesPoint> viewsOverTime) {
        this.viewsOverTime = viewsOverTime != null ? viewsOverTime : new ArrayList<>();
    }

    public List<TimeSeriesPoint> getUserGrowthOverTime() {
        return userGrowthOverTime;
    }

    public void setUserGrowthOverTime(List<TimeSeriesPoint> userGrowthOverTime) {
        this.userGrowthOverTime = userGrowthOverTime != null ? userGrowthOverTime : new ArrayList<>();
    }

    public List<TimeSeriesPoint> getRevenueOverTime() {
        return revenueOverTime;
    }

    public void setRevenueOverTime(List<TimeSeriesPoint> revenueOverTime) {
        this.revenueOverTime = revenueOverTime != null ? revenueOverTime : new ArrayList<>();
    }
}
