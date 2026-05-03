package com.delivery.entity;

public enum OrderStatus {
    PENDING("待派单"),
    ASSIGNED("已派单"),
    ACCEPTED("已接单"),
    PICKING_UP("取餐中"),
    DELIVERING("配送中"),
    DELIVERED("已完成"),
    CANCELLED("已取消"),
    REASSIGNING("重新派单中"),
    TIMEOUT("已超时");

    private final String description;

    OrderStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}