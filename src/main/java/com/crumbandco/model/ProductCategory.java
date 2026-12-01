package com.crumbandco.model;

public enum ProductCategory {
    BREADS("Breads"),
    CAKES("Cakes"),
    PASTRIES("Pastries"),
    COOKIES("Cookies"),
    BEVERAGES("Beverages");

    private final String displayName;

    ProductCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /** Returns the matching category, or null when the value is unknown. */
    public static ProductCategory fromString(String value) {
        if (value == null) {
            return null;
        }
        for (ProductCategory category : values()) {
            if (category.name().equalsIgnoreCase(value.trim())
                    || category.displayName.equalsIgnoreCase(value.trim())) {
                return category;
            }
        }
        return null;
    }
}
