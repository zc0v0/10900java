package com.delivery.entity;

public enum ExceptionSeverity {
    LOW("低"),
    MEDIUM("中"),
    HIGH("高"),
    CRITICAL("严重");

    private final String description;

    ExceptionSeverity(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}