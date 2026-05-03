package com.delivery.entity;

public enum RiderStatus {
    OFFLINE("离线"),
    AVAILABLE("空闲"),
    BUSY("忙碌"),
    RESTRICTED("受限"),
    CIRCUIT_BREAKER("熔断中");

    private final String description;

    RiderStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}