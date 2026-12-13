package com.beautyzone.entity;

public enum PaymentMethod {
    CASH("Cash"), UPI("UPI"), CARD("Card"), BANK_TRANSFER("Bank transfer");

    private final String label;

    PaymentMethod(String label) { this.label = label; }

    public String getLabel() { return label; }
}
