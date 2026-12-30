package com.evcharging.entity;

public enum SessionStatus {
    IN_PROGRESS("In Progress"),
    COMPLETED("Completed"),
    STOPPED("Stopped");

    private final String displayName;

    SessionStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
