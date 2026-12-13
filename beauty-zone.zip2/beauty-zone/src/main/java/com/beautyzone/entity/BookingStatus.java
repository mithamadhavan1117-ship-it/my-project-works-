package com.beautyzone.entity;

public enum BookingStatus {
    PENDING("Pending", "warning"),
    CONFIRMED("Confirmed", "success"),
    COMPLETED("Completed", "primary"),
    REJECTED("Rejected", "danger"),
    CANCELLED("Cancelled", "secondary");

    private final String label;
    private final String badge;

    BookingStatus(String label, String badge) {
        this.label = label;
        this.badge = badge;
    }

    public String getLabel() { return label; }
    public String getBadge() { return badge; }

    /** Active bookings hold an appointment slot. */
    public boolean isActive() { return this == PENDING || this == CONFIRMED; }
}
