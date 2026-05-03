package com.delivery.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "orders")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String orderNo;

    private Long businessDistrictId;
    private String businessDistrictName;

    private String restaurantName;
    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "latitude", column = @Column(name = "restaurant_lat")),
        @AttributeOverride(name = "longitude", column = @Column(name = "restaurant_lng"))
    })
    private Location restaurantLocation;

    private String customerName;
    private String customerPhone;
    private String customerAddress;
    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "latitude", column = @Column(name = "customer_lat")),
        @AttributeOverride(name = "longitude", column = @Column(name = "customer_lng"))
    })
    private Location customerLocation;

    private Double orderAmount;
    private Integer estimatedDeliveryTime;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    private Long assignedRiderId;
    private String riderName;

    private LocalDateTime createTime;
    private LocalDateTime acceptTime;
    private LocalDateTime pickupTime;
    private LocalDateTime deliveryTime;
    private LocalDateTime estimatedDeliveryTimeLimit;

    private Boolean isTimeout;
    private Double actualDeliveryTime;

    private Long reassignedFromRiderId;
    private Integer reassignmentCount;

    public Order() {
    }

    @PrePersist
    public void prePersist() {
        if (createTime == null) {
            createTime = LocalDateTime.now();
        }
        if (status == null) {
            status = OrderStatus.PENDING;
        }
        if (isTimeout == null) {
            isTimeout = false;
        }
        if (reassignmentCount == null) {
            reassignmentCount = 0;
        }
        if (estimatedDeliveryTimeLimit == null && estimatedDeliveryTime != null) {
            estimatedDeliveryTimeLimit = createTime.plusMinutes(estimatedDeliveryTime);
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getOrderNo() { return orderNo; }
    public void setOrderNo(String orderNo) { this.orderNo = orderNo; }
    public Long getBusinessDistrictId() { return businessDistrictId; }
    public void setBusinessDistrictId(Long businessDistrictId) { this.businessDistrictId = businessDistrictId; }
    public String getBusinessDistrictName() { return businessDistrictName; }
    public void setBusinessDistrictName(String businessDistrictName) { this.businessDistrictName = businessDistrictName; }
    public String getRestaurantName() { return restaurantName; }
    public void setRestaurantName(String restaurantName) { this.restaurantName = restaurantName; }
    public Location getRestaurantLocation() { return restaurantLocation; }
    public void setRestaurantLocation(Location restaurantLocation) { this.restaurantLocation = restaurantLocation; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getCustomerPhone() { return customerPhone; }
    public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }
    public String getCustomerAddress() { return customerAddress; }
    public void setCustomerAddress(String customerAddress) { this.customerAddress = customerAddress; }
    public Location getCustomerLocation() { return customerLocation; }
    public void setCustomerLocation(Location customerLocation) { this.customerLocation = customerLocation; }
    public Double getOrderAmount() { return orderAmount; }
    public void setOrderAmount(Double orderAmount) { this.orderAmount = orderAmount; }
    public Integer getEstimatedDeliveryTime() { return estimatedDeliveryTime; }
    public void setEstimatedDeliveryTime(Integer estimatedDeliveryTime) { this.estimatedDeliveryTime = estimatedDeliveryTime; }
    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }
    public Long getAssignedRiderId() { return assignedRiderId; }
    public void setAssignedRiderId(Long assignedRiderId) { this.assignedRiderId = assignedRiderId; }
    public String getRiderName() { return riderName; }
    public void setRiderName(String riderName) { this.riderName = riderName; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getAcceptTime() { return acceptTime; }
    public void setAcceptTime(LocalDateTime acceptTime) { this.acceptTime = acceptTime; }
    public LocalDateTime getPickupTime() { return pickupTime; }
    public void setPickupTime(LocalDateTime pickupTime) { this.pickupTime = pickupTime; }
    public LocalDateTime getDeliveryTime() { return deliveryTime; }
    public void setDeliveryTime(LocalDateTime deliveryTime) { this.deliveryTime = deliveryTime; }
    public LocalDateTime getEstimatedDeliveryTimeLimit() { return estimatedDeliveryTimeLimit; }
    public void setEstimatedDeliveryTimeLimit(LocalDateTime estimatedDeliveryTimeLimit) { this.estimatedDeliveryTimeLimit = estimatedDeliveryTimeLimit; }
    public Boolean getIsTimeout() { return isTimeout; }
    public void setIsTimeout(Boolean isTimeout) { this.isTimeout = isTimeout; }
    public Double getActualDeliveryTime() { return actualDeliveryTime; }
    public void setActualDeliveryTime(Double actualDeliveryTime) { this.actualDeliveryTime = actualDeliveryTime; }
    public Long getReassignedFromRiderId() { return reassignedFromRiderId; }
    public void setReassignedFromRiderId(Long reassignedFromRiderId) { this.reassignedFromRiderId = reassignedFromRiderId; }
    public Integer getReassignmentCount() { return reassignmentCount; }
    public void setReassignmentCount(Integer reassignmentCount) { this.reassignmentCount = reassignmentCount; }

    public static OrderBuilder builder() {
        return new OrderBuilder();
    }

    public static class OrderBuilder {
        private Order order = new Order();

        public OrderBuilder id(Long id) { order.setId(id); return this; }
        public OrderBuilder orderNo(String orderNo) { order.setOrderNo(orderNo); return this; }
        public OrderBuilder businessDistrictId(Long businessDistrictId) { order.setBusinessDistrictId(businessDistrictId); return this; }
        public OrderBuilder businessDistrictName(String businessDistrictName) { order.setBusinessDistrictName(businessDistrictName); return this; }
        public OrderBuilder restaurantName(String restaurantName) { order.setRestaurantName(restaurantName); return this; }
        public OrderBuilder restaurantLocation(Location restaurantLocation) { order.setRestaurantLocation(restaurantLocation); return this; }
        public OrderBuilder customerName(String customerName) { order.setCustomerName(customerName); return this; }
        public OrderBuilder customerPhone(String customerPhone) { order.setCustomerPhone(customerPhone); return this; }
        public OrderBuilder customerAddress(String customerAddress) { order.setCustomerAddress(customerAddress); return this; }
        public OrderBuilder customerLocation(Location customerLocation) { order.setCustomerLocation(customerLocation); return this; }
        public OrderBuilder orderAmount(Double orderAmount) { order.setOrderAmount(orderAmount); return this; }
        public OrderBuilder estimatedDeliveryTime(Integer estimatedDeliveryTime) { order.setEstimatedDeliveryTime(estimatedDeliveryTime); return this; }
        public OrderBuilder status(OrderStatus status) { order.setStatus(status); return this; }
        public OrderBuilder assignedRiderId(Long assignedRiderId) { order.setAssignedRiderId(assignedRiderId); return this; }
        public OrderBuilder riderName(String riderName) { order.setRiderName(riderName); return this; }
        public OrderBuilder createTime(LocalDateTime createTime) { order.setCreateTime(createTime); return this; }
        public OrderBuilder acceptTime(LocalDateTime acceptTime) { order.setAcceptTime(acceptTime); return this; }
        public OrderBuilder pickupTime(LocalDateTime pickupTime) { order.setPickupTime(pickupTime); return this; }
        public OrderBuilder deliveryTime(LocalDateTime deliveryTime) { order.setDeliveryTime(deliveryTime); return this; }
        public OrderBuilder estimatedDeliveryTimeLimit(LocalDateTime estimatedDeliveryTimeLimit) { order.setEstimatedDeliveryTimeLimit(estimatedDeliveryTimeLimit); return this; }
        public OrderBuilder isTimeout(Boolean isTimeout) { order.setIsTimeout(isTimeout); return this; }
        public OrderBuilder actualDeliveryTime(Double actualDeliveryTime) { order.setActualDeliveryTime(actualDeliveryTime); return this; }
        public OrderBuilder reassignedFromRiderId(Long reassignedFromRiderId) { order.setReassignedFromRiderId(reassignedFromRiderId); return this; }
        public OrderBuilder reassignmentCount(Integer reassignmentCount) { order.setReassignmentCount(reassignmentCount); return this; }

        public Order build() {
            return order;
        }
    }
}