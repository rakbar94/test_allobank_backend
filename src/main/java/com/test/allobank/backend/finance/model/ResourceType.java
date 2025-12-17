package com.test.allobank.backend.finance.model;

public enum ResourceType {
    LATEST_IDR_RATES("latest_idr_rates"),
    HISTORICAL_IDR_USD("historical_idr_usd"),
    SUPPORTED_CURRENCIES("supported_currencies");

    private final String value;

    ResourceType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static ResourceType fromValue(String value) {
        for (ResourceType resourceType : values()) {
            if (resourceType.value.equalsIgnoreCase(value)) {
                return resourceType;
            }
        }
        throw new IllegalArgumentException("Unknown resource type: " + value);
    }
}
