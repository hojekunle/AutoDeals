package com.autodeals.application.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class TimeSeriesPoint {

    private LocalDate date;
    private long count;
    private BigDecimal amount;

    public TimeSeriesPoint() {
    }

    public TimeSeriesPoint(LocalDate date, long count) {
        this.date = date;
        this.count = count;
    }

    public TimeSeriesPoint(LocalDate date, long count, BigDecimal amount) {
        this.date = date;
        this.count = count;
        this.amount = amount;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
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
