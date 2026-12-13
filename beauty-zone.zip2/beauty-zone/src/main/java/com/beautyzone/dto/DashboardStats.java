package com.beautyzone.dto;

import java.math.BigDecimal;

public class DashboardStats {
    private long totalCustomers;
    private long totalServices;
    private long totalBookings;
    private long pendingRequests;
    private long confirmed;
    private long completed;
    private long cancelledOrRejected;
    private long openSlots;
    private BigDecimal revenue = BigDecimal.ZERO;

    public long getTotalCustomers() { return totalCustomers; }
    public void setTotalCustomers(long v) { this.totalCustomers = v; }
    public long getTotalServices() { return totalServices; }
    public void setTotalServices(long v) { this.totalServices = v; }
    public long getTotalBookings() { return totalBookings; }
    public void setTotalBookings(long v) { this.totalBookings = v; }
    public long getPendingRequests() { return pendingRequests; }
    public void setPendingRequests(long v) { this.pendingRequests = v; }
    public long getConfirmed() { return confirmed; }
    public void setConfirmed(long v) { this.confirmed = v; }
    public long getCompleted() { return completed; }
    public void setCompleted(long v) { this.completed = v; }
    public long getCancelledOrRejected() { return cancelledOrRejected; }
    public void setCancelledOrRejected(long v) { this.cancelledOrRejected = v; }
    public long getOpenSlots() { return openSlots; }
    public void setOpenSlots(long v) { this.openSlots = v; }
    public BigDecimal getRevenue() { return revenue; }
    public void setRevenue(BigDecimal revenue) { this.revenue = revenue; }
}
