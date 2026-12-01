package com.crumbandco.model;

public enum Availability {
    AVAILABLE("Available"),
    LIMITED("Limited stock"),
    SOLD_OUT("Sold out today");

    private final String displayName;

    Availability(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
