package com.evcharging.entity;

public enum PaymentMethod {
    UPI("UPI (Simulated)"),
    CARD("Credit / Debit Card (Simulated)"),
    CASH("Cash");

    private final String displayName;

    PaymentMethod(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
