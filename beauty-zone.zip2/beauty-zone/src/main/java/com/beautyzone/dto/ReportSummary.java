package com.beautyzone.dto;

import java.math.BigDecimal;

public class ReportSummary {
    private int totalBookings;
    private int pending;
    private int confirmed;
    private int completed;
    private int cancelledOrRejected;
    private BigDecimal bookedValue = BigDecimal.ZERO;
    private BigDecimal collected = BigDecimal.ZERO;

    public int getTotalBookings() { return totalBookings; }
    public void setTotalBookings(int v) { this.totalBookings = v; }
    public int getPending() { return pending; }
    public void setPending(int v) { this.pending = v; }
    public int getConfirmed() { return confirmed; }
    public void setConfirmed(int v) { this.confirmed = v; }
    public int getCompleted() { return completed; }
    public void setCompleted(int v) { this.completed = v; }
    public int getCancelledOrRejected() { return cancelledOrRejected; }
    public void setCancelledOrRejected(int v) { this.cancelledOrRejected = v; }
    public BigDecimal getBookedValue() { return bookedValue; }
    public void setBookedValue(BigDecimal v) { this.bookedValue = v; }
    public BigDecimal getCollected() { return collected; }
    public void setCollected(BigDecimal v) { this.collected = v; }
}
