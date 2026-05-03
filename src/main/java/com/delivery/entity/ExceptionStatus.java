package com.delivery.entity;

public enum ExceptionStatus {
    OPEN("待处理"),
    IN_PROGRESS("处理中"),
    RESOLVED("已解决"),
    CLOSED("已关闭");

    private final String description;

    ExceptionStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}