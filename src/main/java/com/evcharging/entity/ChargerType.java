package com.evcharging.entity;

public enum ChargerType {
    AC("AC Charging"),
    DC_FAST("DC Fast Charging");

    private final String displayName;

    ChargerType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
