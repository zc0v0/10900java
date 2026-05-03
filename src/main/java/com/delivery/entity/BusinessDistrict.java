package com.delivery.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "business_districts")
public class BusinessDistrict {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String districtNo;

    private String name;
    private String description;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "latitude", column = @Column(name = "center_lat")),
        @AttributeOverride(name = "longitude", column = @Column(name = "center_lng"))
    })
    private Location center;

    private Double radius;

    private Integer totalRiders;
    private Integer availableRiders;
    private Integer busyRiders;

    private Integer ordersPending;
    private Integer ordersInProgress;
    private Integer deliveringOrders;
    private Integer completedOrders;
    private Integer ordersCompletedToday;
    private Integer ordersTotal;

    private Integer ordersLast5Min;
    private Integer ordersLast10Min;

    private Double orderIntensity;
    private Double capacityRatio;

    private Boolean isSurge;
    private Boolean isBurstOrderStatus;
    private LocalDateTime surgeStartTime;
    private LocalDateTime burstOrderStartTime;
    private Integer surgeLevel;
    private Integer burstOrderLevel;

    private Double onTimeRate;
    private Double heatmapIntensity;
    private Double efficiencyScore;

    private LocalDateTime lastUpdateTime;
    private LocalDateTime createTime;

    public BusinessDistrict() {
    }

    @PrePersist
    public void prePersist() {
        if (createTime == null) {
            createTime = LocalDateTime.now();
        }
        if (lastUpdateTime == null) {
            lastUpdateTime = LocalDateTime.now();
        }
        if (totalRiders == null) {
            totalRiders = 0;
        }
        if (availableRiders == null) {
            availableRiders = 0;
        }
        if (busyRiders == null) {
            busyRiders = 0;
        }
        if (ordersPending == null) {
            ordersPending = 0;
        }
        if (ordersInProgress == null) {
            ordersInProgress = 0;
        }
        if (deliveringOrders == null) {
            deliveringOrders = 0;
        }
        if (completedOrders == null) {
            completedOrders = 0;
        }
        if (ordersCompletedToday == null) {
            ordersCompletedToday = 0;
        }
        if (ordersTotal == null) {
            ordersTotal = 0;
        }
        if (ordersLast5Min == null) {
            ordersLast5Min = 0;
        }
        if (ordersLast10Min == null) {
            ordersLast10Min = 0;
        }
        if (orderIntensity == null) {
            orderIntensity = 0.0;
        }
        if (capacityRatio == null) {
            capacityRatio = 1.0;
        }
        if (isSurge == null) {
            isSurge = false;
        }
        if (isBurstOrderStatus == null) {
            isBurstOrderStatus = false;
        }
        if (surgeLevel == null) {
            surgeLevel = 0;
        }
        if (burstOrderLevel == null) {
            burstOrderLevel = 0;
        }
        if (onTimeRate == null) {
            onTimeRate = 100.0;
        }
        if (heatmapIntensity == null) {
            heatmapIntensity = 0.0;
        }
        if (efficiencyScore == null) {
            efficiencyScore = 1.0;
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getDistrictNo() { return districtNo; }
    public void setDistrictNo(String districtNo) { this.districtNo = districtNo; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Location getCenter() { return center; }
    public void setCenter(Location center) { this.center = center; }
    public Double getRadius() { return radius; }
    public void setRadius(Double radius) { this.radius = radius; }
    public Double getRadiusKm() { return radius; }
    public void setRadiusKm(Double radiusKm) { this.radius = radiusKm; }
    public Integer getTotalRiders() { return totalRiders; }
    public void setTotalRiders(Integer totalRiders) { this.totalRiders = totalRiders; }
    public Integer getAvailableRiders() { return availableRiders; }
    public void setAvailableRiders(Integer availableRiders) { this.availableRiders = availableRiders; }
    public Integer getBusyRiders() { return busyRiders; }
    public void setBusyRiders(Integer busyRiders) { this.busyRiders = busyRiders; }
    public Integer getOrdersPending() { return ordersPending; }
    public void setOrdersPending(Integer ordersPending) { this.ordersPending = ordersPending; }
    public Integer getOrdersInProgress() { return ordersInProgress; }
    public void setOrdersInProgress(Integer ordersInProgress) { this.ordersInProgress = ordersInProgress; }
    public Integer getDeliveringOrders() { return deliveringOrders; }
    public void setDeliveringOrders(Integer deliveringOrders) { this.deliveringOrders = deliveringOrders; }
    public Integer getCompletedOrders() { return completedOrders; }
    public void setCompletedOrders(Integer completedOrders) { this.completedOrders = completedOrders; }
    public Integer getOrdersCompletedToday() { return ordersCompletedToday; }
    public void setOrdersCompletedToday(Integer ordersCompletedToday) { this.ordersCompletedToday = ordersCompletedToday; }
    public Integer getOrdersTotal() { return ordersTotal; }
    public void setOrdersTotal(Integer ordersTotal) { this.ordersTotal = ordersTotal; }
    public Integer getOrdersLast5Min() { return ordersLast5Min; }
    public void setOrdersLast5Min(Integer ordersLast5Min) { this.ordersLast5Min = ordersLast5Min; }
    public Integer getOrdersLast10Min() { return ordersLast10Min; }
    public void setOrdersLast10Min(Integer ordersLast10Min) { this.ordersLast10Min = ordersLast10Min; }
    public Double getOrderIntensity() { return orderIntensity; }
    public void setOrderIntensity(Double orderIntensity) { this.orderIntensity = orderIntensity; }
    public Double getCapacityRatio() { return capacityRatio; }
    public void setCapacityRatio(Double capacityRatio) { this.capacityRatio = capacityRatio; }
    public Boolean getIsSurge() { return isSurge; }
    public void setIsSurge(Boolean isSurge) { this.isSurge = isSurge; }
    public Boolean getIsBurstOrderStatus() { return isBurstOrderStatus; }
    public void setIsBurstOrderStatus(Boolean isBurstOrderStatus) { this.isBurstOrderStatus = isBurstOrderStatus; }
    public LocalDateTime getSurgeStartTime() { return surgeStartTime; }
    public void setSurgeStartTime(LocalDateTime surgeStartTime) { this.surgeStartTime = surgeStartTime; }
    public LocalDateTime getBurstOrderStartTime() { return burstOrderStartTime; }
    public void setBurstOrderStartTime(LocalDateTime burstOrderStartTime) { this.burstOrderStartTime = burstOrderStartTime; }
    public Integer getSurgeLevel() { return surgeLevel; }
    public void setSurgeLevel(Integer surgeLevel) { this.surgeLevel = surgeLevel; }
    public Integer getBurstOrderLevel() { return burstOrderLevel; }
    public void setBurstOrderLevel(Integer burstOrderLevel) { this.burstOrderLevel = burstOrderLevel; }
    public Double getOnTimeRate() { return onTimeRate; }
    public void setOnTimeRate(Double onTimeRate) { this.onTimeRate = onTimeRate; }
    public Double getHeatmapIntensity() { return heatmapIntensity; }
    public void setHeatmapIntensity(Double heatmapIntensity) { this.heatmapIntensity = heatmapIntensity; }
    public Double getEfficiencyScore() { return efficiencyScore; }
    public void setEfficiencyScore(Double efficiencyScore) { this.efficiencyScore = efficiencyScore; }
    public LocalDateTime getLastUpdateTime() { return lastUpdateTime; }
    public void setLastUpdateTime(LocalDateTime lastUpdateTime) { this.lastUpdateTime = lastUpdateTime; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public Double getCenterLat() {
        return center != null ? center.getLatitude() : null;
    }

    public Double getCenterLng() {
        return center != null ? center.getLongitude() : null;
    }

    public static BusinessDistrictBuilder builder() {
        return new BusinessDistrictBuilder();
    }

    public static class BusinessDistrictBuilder {
        private BusinessDistrict district = new BusinessDistrict();

        public BusinessDistrictBuilder id(Long id) { district.setId(id); return this; }
        public BusinessDistrictBuilder districtNo(String districtNo) { district.setDistrictNo(districtNo); return this; }
        public BusinessDistrictBuilder name(String name) { district.setName(name); return this; }
        public BusinessDistrictBuilder description(String description) { district.setDescription(description); return this; }
        public BusinessDistrictBuilder center(Location center) { district.setCenter(center); return this; }
        public BusinessDistrictBuilder centerLat(Double centerLat) { 
            if (district.getCenter() == null) {
                district.setCenter(new Location(centerLat, 0.0));
            } else {
                district.setCenter(new Location(centerLat, district.getCenter().getLongitude()));
            }
            return this; 
        }
        public BusinessDistrictBuilder centerLng(Double centerLng) { 
            if (district.getCenter() == null) {
                district.setCenter(new Location(0.0, centerLng));
            } else {
                district.setCenter(new Location(district.getCenter().getLatitude(), centerLng));
            }
            return this; 
        }
        public BusinessDistrictBuilder radius(Double radius) { district.setRadius(radius); return this; }
        public BusinessDistrictBuilder radiusKm(Double radiusKm) { district.setRadiusKm(radiusKm); return this; }
        public BusinessDistrictBuilder totalRiders(Integer totalRiders) { district.setTotalRiders(totalRiders); return this; }
        public BusinessDistrictBuilder availableRiders(Integer availableRiders) { district.setAvailableRiders(availableRiders); return this; }
        public BusinessDistrictBuilder busyRiders(Integer busyRiders) { district.setBusyRiders(busyRiders); return this; }
        public BusinessDistrictBuilder ordersPending(Integer ordersPending) { district.setOrdersPending(ordersPending); return this; }
        public BusinessDistrictBuilder ordersInProgress(Integer ordersInProgress) { district.setOrdersInProgress(ordersInProgress); return this; }
        public BusinessDistrictBuilder deliveringOrders(Integer deliveringOrders) { district.setDeliveringOrders(deliveringOrders); return this; }
        public BusinessDistrictBuilder completedOrders(Integer completedOrders) { district.setCompletedOrders(completedOrders); return this; }
        public BusinessDistrictBuilder ordersCompletedToday(Integer ordersCompletedToday) { district.setOrdersCompletedToday(ordersCompletedToday); return this; }
        public BusinessDistrictBuilder ordersTotal(Integer ordersTotal) { district.setOrdersTotal(ordersTotal); return this; }
        public BusinessDistrictBuilder ordersLast5Min(Integer ordersLast5Min) { district.setOrdersLast5Min(ordersLast5Min); return this; }
        public BusinessDistrictBuilder ordersLast10Min(Integer ordersLast10Min) { district.setOrdersLast10Min(ordersLast10Min); return this; }
        public BusinessDistrictBuilder orderIntensity(Double orderIntensity) { district.setOrderIntensity(orderIntensity); return this; }
        public BusinessDistrictBuilder capacityRatio(Double capacityRatio) { district.setCapacityRatio(capacityRatio); return this; }
        public BusinessDistrictBuilder isSurge(Boolean isSurge) { district.setIsSurge(isSurge); return this; }
        public BusinessDistrictBuilder isBurstOrderStatus(Boolean isBurstOrderStatus) { district.setIsBurstOrderStatus(isBurstOrderStatus); return this; }
        public BusinessDistrictBuilder surgeStartTime(LocalDateTime surgeStartTime) { district.setSurgeStartTime(surgeStartTime); return this; }
        public BusinessDistrictBuilder burstOrderStartTime(LocalDateTime burstOrderStartTime) { district.setBurstOrderStartTime(burstOrderStartTime); return this; }
        public BusinessDistrictBuilder surgeLevel(Integer surgeLevel) { district.setSurgeLevel(surgeLevel); return this; }
        public BusinessDistrictBuilder burstOrderLevel(Integer burstOrderLevel) { district.setBurstOrderLevel(burstOrderLevel); return this; }
        public BusinessDistrictBuilder onTimeRate(Double onTimeRate) { district.setOnTimeRate(onTimeRate); return this; }
        public BusinessDistrictBuilder heatmapIntensity(Double heatmapIntensity) { district.setHeatmapIntensity(heatmapIntensity); return this; }
        public BusinessDistrictBuilder efficiencyScore(Double efficiencyScore) { district.setEfficiencyScore(efficiencyScore); return this; }
        public BusinessDistrictBuilder lastUpdateTime(LocalDateTime lastUpdateTime) { district.setLastUpdateTime(lastUpdateTime); return this; }
        public BusinessDistrictBuilder createTime(LocalDateTime createTime) { district.setCreateTime(createTime); return this; }

        public BusinessDistrict build() {
            return district;
        }
    }
}