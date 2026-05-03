package com.delivery.entity;

public enum ExceptionType {
    ORDER_TIMEOUT("订单超时"),
    DISTRICT_SURGE("商圈爆单"),
    RIDER_UNDERPERFORM("骑手表现异常"),
    CAPACITY_SHORTAGE("运力不足"),
    ORDER_REASSIGN_NEEDED("订单需要重新分配"),
    RIDER_CIRCUIT_BREAKER("骑手熔断"),
    DISTRICT_FALLBACK("商圈降级");

    private final String description;

    ExceptionType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}