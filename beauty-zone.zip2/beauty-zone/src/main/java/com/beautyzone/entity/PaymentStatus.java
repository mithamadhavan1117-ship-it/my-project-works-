package com.beautyzone.entity;

public enum PaymentStatus {
    PENDING("Pending", "warning"),
    PAID("Paid", "success"),
    FAILED("Failed", "danger"),
    REFUNDED("Refunded", "info");

    private final String label;
    private final String badge;

    PaymentStatus(String label, String badge) {
        this.label = label;
        this.badge = badge;
    }

    public String getLabel() { return label; }
    public String getBadge() { return badge; }
}
