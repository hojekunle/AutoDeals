package com.autodeals.application.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class AdminSalesReportDto {

    private long totalInventory;
    private long auctionsConverted;
    private long depositSalesCount;
    private long convertedSalesCount;
    private BigDecimal depositRevenue = BigDecimal.ZERO;
    private BigDecimal convertedSalesRevenue = BigDecimal.ZERO;
    private List<CategoryMetric> inventoryByCategory = new ArrayList<>();
    private List<CategoryMetric> revenueByCategory = new ArrayList<>();
    private List<TimeSeriesPoint> depositRevenueOverTime = new ArrayList<>();
    private List<TimeSeriesPoint> convertedRevenueOverTime = new ArrayList<>();
    private List<ReportRow> rows = new ArrayList<>();
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;

    public long getTotalInventory() {
        return totalInventory;
    }

    public void setTotalInventory(long totalInventory) {
        this.totalInventory = totalInventory;
    }

    public long getAuctionsConverted() {
        return auctionsConverted;
    }

    public void setAuctionsConverted(long auctionsConverted) {
        this.auctionsConverted = auctionsConverted;
    }

    public long getDepositSalesCount() {
        return depositSalesCount;
    }

    public void setDepositSalesCount(long depositSalesCount) {
        this.depositSalesCount = depositSalesCount;
    }

    public long getConvertedSalesCount() {
        return convertedSalesCount;
    }

    public void setConvertedSalesCount(long convertedSalesCount) {
        this.convertedSalesCount = convertedSalesCount;
    }

    public BigDecimal getDepositRevenue() {
        return depositRevenue;
    }

    public void setDepositRevenue(BigDecimal depositRevenue) {
        this.depositRevenue = depositRevenue;
    }

    public BigDecimal getConvertedSalesRevenue() {
        return convertedSalesRevenue;
    }

    public void setConvertedSalesRevenue(BigDecimal convertedSalesRevenue) {
        this.convertedSalesRevenue = convertedSalesRevenue;
    }

    public List<CategoryMetric> getInventoryByCategory() {
        return inventoryByCategory;
    }

    public void setInventoryByCategory(List<CategoryMetric> inventoryByCategory) {
        this.inventoryByCategory = inventoryByCategory != null ? inventoryByCategory : new ArrayList<>();
    }

    public List<CategoryMetric> getRevenueByCategory() {
        return revenueByCategory;
    }

    public void setRevenueByCategory(List<CategoryMetric> revenueByCategory) {
        this.revenueByCategory = revenueByCategory != null ? revenueByCategory : new ArrayList<>();
    }

    public List<TimeSeriesPoint> getDepositRevenueOverTime() {
        return depositRevenueOverTime;
    }

    public void setDepositRevenueOverTime(List<TimeSeriesPoint> depositRevenueOverTime) {
        this.depositRevenueOverTime = depositRevenueOverTime != null ? depositRevenueOverTime : new ArrayList<>();
    }

    public List<TimeSeriesPoint> getConvertedRevenueOverTime() {
        return convertedRevenueOverTime;
    }

    public void setConvertedRevenueOverTime(List<TimeSeriesPoint> convertedRevenueOverTime) {
        this.convertedRevenueOverTime = convertedRevenueOverTime != null ? convertedRevenueOverTime : new ArrayList<>();
    }

    public List<ReportRow> getRows() {
        return rows;
    }

    public void setRows(List<ReportRow> rows) {
        this.rows = rows != null ? rows : new ArrayList<>();
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public long getTotalElements() {
        return totalElements;
    }

    public void setTotalElements(long totalElements) {
        this.totalElements = totalElements;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public void setTotalPages(int totalPages) {
        this.totalPages = totalPages;
    }

    public static class CategoryMetric {
        private String category;
        private long count;
        private BigDecimal amount = BigDecimal.ZERO;

        public CategoryMetric() {
        }

        public CategoryMetric(String category, long count, BigDecimal amount) {
            this.category = category;
            this.count = count;
            this.amount = amount != null ? amount : BigDecimal.ZERO;
        }

        public String getCategory() {
            return category;
        }

        public void setCategory(String category) {
            this.category = category;
        }

        public long getCount() {
            return count;
        }

        public void setCount(long count) {
            this.count = count;
        }

        public BigDecimal getAmount() {
            return amount;
        }

        public void setAmount(BigDecimal amount) {
            this.amount = amount;
        }
    }

    public static class ReportRow {
        private UUID listingId;
        private String title;
        private String category;
        private String bodyType;
        private String listingStatus;
        private String saleType;
        private BigDecimal listPrice;
        private BigDecimal depositRevenue;
        private BigDecimal convertedRevenue;
        private String orderStatus;
        private Instant updatedAt;

        public UUID getListingId() {
            return listingId;
        }

        public void setListingId(UUID listingId) {
            this.listingId = listingId;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getCategory() {
            return category;
        }

        public void setCategory(String category) {
            this.category = category;
        }

        public String getBodyType() {
            return bodyType;
        }

        public void setBodyType(String bodyType) {
            this.bodyType = bodyType;
        }

        public String getListingStatus() {
            return listingStatus;
        }

        public void setListingStatus(String listingStatus) {
            this.listingStatus = listingStatus;
        }

        public String getSaleType() {
            return saleType;
        }

        public void setSaleType(String saleType) {
            this.saleType = saleType;
        }

        public BigDecimal getListPrice() {
            return listPrice;
        }

        public void setListPrice(BigDecimal listPrice) {
            this.listPrice = listPrice;
        }

        public BigDecimal getDepositRevenue() {
            return depositRevenue;
        }

        public void setDepositRevenue(BigDecimal depositRevenue) {
            this.depositRevenue = depositRevenue;
        }

        public BigDecimal getConvertedRevenue() {
            return convertedRevenue;
        }

        public void setConvertedRevenue(BigDecimal convertedRevenue) {
            this.convertedRevenue = convertedRevenue;
        }

        public String getOrderStatus() {
            return orderStatus;
        }

        public void setOrderStatus(String orderStatus) {
            this.orderStatus = orderStatus;
        }

        public Instant getUpdatedAt() {
            return updatedAt;
        }

        public void setUpdatedAt(Instant updatedAt) {
            this.updatedAt = updatedAt;
        }
    }
}
