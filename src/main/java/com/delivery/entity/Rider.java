package com.delivery.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "riders")
public class Rider {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String riderNo;

    private String name;
    private String phone;

    private Long businessDistrictId;
    private String businessDistrictName;

    @Enumerated(EnumType.STRING)
    private RiderStatus status;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "latitude", column = @Column(name = "current_lat")),
        @AttributeOverride(name = "longitude", column = @Column(name = "current_lng"))
    })
    private Location currentLocation;

    private Integer currentOrderCount;
    private Integer maxOrderCapacity;

    private Double totalDeliveryDistance;
    private Integer totalDeliveredOrders;
    private Integer totalTimeoutOrders;
    private Double score;
    private Double rating;
    private Integer ratingCount;

    private Double onTimeRate;
    private Integer timeoutsToday;
    private Integer reassignmentsToday;

    private Boolean isCircuitBreakerOpen;
    private LocalDateTime circuitBreakerOpenTime;
    private Boolean isCircuitBreakerTriggered;
    private LocalDateTime circuitBreakerTriggerTime;
    private Integer circuitBreakerLevel;

    private LocalDateTime lastOrderTime;
    private LocalDateTime lastActiveTime;
    private LocalDateTime createTime;

    public Rider() {
    }

    @PrePersist
    public void prePersist() {
        if (createTime == null) {
            createTime = LocalDateTime.now();
        }
        if (lastActiveTime == null) {
            lastActiveTime = LocalDateTime.now();
        }
        if (status == null) {
            status = RiderStatus.OFFLINE;
        }
        if (currentOrderCount == null) {
            currentOrderCount = 0;
        }
        if (maxOrderCapacity == null) {
            maxOrderCapacity = 5;
        }
        if (totalDeliveredOrders == null) {
            totalDeliveredOrders = 0;
        }
        if (totalTimeoutOrders == null) {
            totalTimeoutOrders = 0;
        }
        if (totalDeliveryDistance == null) {
            totalDeliveryDistance = 0.0;
        }
        if (score == null) {
            score = 85.0;
        }
        if (rating == null) {
            rating = 4.5;
        }
        if (ratingCount == null) {
            ratingCount = 1;
        }
        if (onTimeRate == null) {
            onTimeRate = 90.0;
        }
        if (timeoutsToday == null) {
            timeoutsToday = 0;
        }
        if (reassignmentsToday == null) {
            reassignmentsToday = 0;
        }
        if (isCircuitBreakerOpen == null) {
            isCircuitBreakerOpen = false;
        }
        if (isCircuitBreakerTriggered == null) {
            isCircuitBreakerTriggered = false;
        }
        if (circuitBreakerLevel == null) {
            circuitBreakerLevel = 0;
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getRiderNo() { return riderNo; }
    public void setRiderNo(String riderNo) { this.riderNo = riderNo; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public Long getBusinessDistrictId() { return businessDistrictId; }
    public void setBusinessDistrictId(Long businessDistrictId) { this.businessDistrictId = businessDistrictId; }
    public String getBusinessDistrictName() { return businessDistrictName; }
    public void setBusinessDistrictName(String businessDistrictName) { this.businessDistrictName = businessDistrictName; }
    public RiderStatus getStatus() { return status; }
    public void setStatus(RiderStatus status) { this.status = status; }
    public Location getCurrentLocation() { return currentLocation; }
    public void setCurrentLocation(Location currentLocation) { this.currentLocation = currentLocation; }
    public Integer getCurrentOrderCount() { return currentOrderCount; }
    public void setCurrentOrderCount(Integer currentOrderCount) { this.currentOrderCount = currentOrderCount; }
    public Integer getMaxOrderCapacity() { return maxOrderCapacity; }
    public void setMaxOrderCapacity(Integer maxOrderCapacity) { this.maxOrderCapacity = maxOrderCapacity; }
    public Double getTotalDeliveryDistance() { return totalDeliveryDistance; }
    public void setTotalDeliveryDistance(Double totalDeliveryDistance) { this.totalDeliveryDistance = totalDeliveryDistance; }
    public Integer getTotalDeliveredOrders() { return totalDeliveredOrders; }
    public void setTotalDeliveredOrders(Integer totalDeliveredOrders) { this.totalDeliveredOrders = totalDeliveredOrders; }
    public Integer getTotalTimeoutOrders() { return totalTimeoutOrders; }
    public void setTotalTimeoutOrders(Integer totalTimeoutOrders) { this.totalTimeoutOrders = totalTimeoutOrders; }
    public Double getScore() { return score; }
    public void setScore(Double score) { this.score = score; }
    public Double getRating() { return rating; }
    public void setRating(Double rating) { this.rating = rating; }
    public Integer getRatingCount() { return ratingCount; }
    public void setRatingCount(Integer ratingCount) { this.ratingCount = ratingCount; }
    public Double getOnTimeRate() { return onTimeRate; }
    public void setOnTimeRate(Double onTimeRate) { this.onTimeRate = onTimeRate; }
    public Integer getTimeoutsToday() { return timeoutsToday; }
    public void setTimeoutsToday(Integer timeoutsToday) { this.timeoutsToday = timeoutsToday; }
    public Integer getReassignmentsToday() { return reassignmentsToday; }
    public void setReassignmentsToday(Integer reassignmentsToday) { this.reassignmentsToday = reassignmentsToday; }
    public Boolean getIsCircuitBreakerOpen() { return isCircuitBreakerOpen; }
    public void setIsCircuitBreakerOpen(Boolean isCircuitBreakerOpen) { this.isCircuitBreakerOpen = isCircuitBreakerOpen; }
    public LocalDateTime getCircuitBreakerOpenTime() { return circuitBreakerOpenTime; }
    public void setCircuitBreakerOpenTime(LocalDateTime circuitBreakerOpenTime) { this.circuitBreakerOpenTime = circuitBreakerOpenTime; }
    public Boolean getIsCircuitBreakerTriggered() { return isCircuitBreakerTriggered; }
    public void setIsCircuitBreakerTriggered(Boolean isCircuitBreakerTriggered) { this.isCircuitBreakerTriggered = isCircuitBreakerTriggered; }
    public LocalDateTime getCircuitBreakerTriggerTime() { return circuitBreakerTriggerTime; }
    public void setCircuitBreakerTriggerTime(LocalDateTime circuitBreakerTriggerTime) { this.circuitBreakerTriggerTime = circuitBreakerTriggerTime; }
    public Integer getCircuitBreakerLevel() { return circuitBreakerLevel; }
    public void setCircuitBreakerLevel(Integer circuitBreakerLevel) { this.circuitBreakerLevel = circuitBreakerLevel; }
    public LocalDateTime getLastOrderTime() { return lastOrderTime; }
    public void setLastOrderTime(LocalDateTime lastOrderTime) { this.lastOrderTime = lastOrderTime; }
    public LocalDateTime getLastActiveTime() { return lastActiveTime; }
    public void setLastActiveTime(LocalDateTime lastActiveTime) { this.lastActiveTime = lastActiveTime; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public static RiderBuilder builder() {
        return new RiderBuilder();
    }

    public static class RiderBuilder {
        private Rider rider = new Rider();

        public RiderBuilder id(Long id) { rider.setId(id); return this; }
        public RiderBuilder riderNo(String riderNo) { rider.setRiderNo(riderNo); return this; }
        public RiderBuilder name(String name) { rider.setName(name); return this; }
        public RiderBuilder phone(String phone) { rider.setPhone(phone); return this; }
        public RiderBuilder businessDistrictId(Long businessDistrictId) { rider.setBusinessDistrictId(businessDistrictId); return this; }
        public RiderBuilder businessDistrictName(String businessDistrictName) { rider.setBusinessDistrictName(businessDistrictName); return this; }
        public RiderBuilder status(RiderStatus status) { rider.setStatus(status); return this; }
        public RiderBuilder currentLocation(Location currentLocation) { rider.setCurrentLocation(currentLocation); return this; }
        public RiderBuilder currentOrderCount(Integer currentOrderCount) { rider.setCurrentOrderCount(currentOrderCount); return this; }
        public RiderBuilder maxOrderCapacity(Integer maxOrderCapacity) { rider.setMaxOrderCapacity(maxOrderCapacity); return this; }
        public RiderBuilder totalDeliveryDistance(Double totalDeliveryDistance) { rider.setTotalDeliveryDistance(totalDeliveryDistance); return this; }
        public RiderBuilder totalDeliveredOrders(Integer totalDeliveredOrders) { rider.setTotalDeliveredOrders(totalDeliveredOrders); return this; }
        public RiderBuilder totalTimeoutOrders(Integer totalTimeoutOrders) { rider.setTotalTimeoutOrders(totalTimeoutOrders); return this; }
        public RiderBuilder score(Double score) { rider.setScore(score); return this; }
        public RiderBuilder rating(Double rating) { rider.setRating(rating); return this; }
        public RiderBuilder ratingCount(Integer ratingCount) { rider.setRatingCount(ratingCount); return this; }
        public RiderBuilder onTimeRate(Double onTimeRate) { rider.setOnTimeRate(onTimeRate); return this; }
        public RiderBuilder timeoutsToday(Integer timeoutsToday) { rider.setTimeoutsToday(timeoutsToday); return this; }
        public RiderBuilder reassignmentsToday(Integer reassignmentsToday) { rider.setReassignmentsToday(reassignmentsToday); return this; }
        public RiderBuilder isCircuitBreakerOpen(Boolean isCircuitBreakerOpen) { rider.setIsCircuitBreakerOpen(isCircuitBreakerOpen); return this; }
        public RiderBuilder circuitBreakerOpenTime(LocalDateTime circuitBreakerOpenTime) { rider.setCircuitBreakerOpenTime(circuitBreakerOpenTime); return this; }
        public RiderBuilder isCircuitBreakerTriggered(Boolean isCircuitBreakerTriggered) { rider.setIsCircuitBreakerTriggered(isCircuitBreakerTriggered); return this; }
        public RiderBuilder circuitBreakerTriggerTime(LocalDateTime circuitBreakerTriggerTime) { rider.setCircuitBreakerTriggerTime(circuitBreakerTriggerTime); return this; }
        public RiderBuilder circuitBreakerLevel(Integer circuitBreakerLevel) { rider.setCircuitBreakerLevel(circuitBreakerLevel); return this; }
        public RiderBuilder lastOrderTime(LocalDateTime lastOrderTime) { rider.setLastOrderTime(lastOrderTime); return this; }
        public RiderBuilder lastActiveTime(LocalDateTime lastActiveTime) { rider.setLastActiveTime(lastActiveTime); return this; }
        public RiderBuilder createTime(LocalDateTime createTime) { rider.setCreateTime(createTime); return this; }

        public Rider build() {
            return rider;
        }
    }
}