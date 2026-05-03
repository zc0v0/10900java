package com.delivery.service;

import com.delivery.entity.*;
import com.delivery.repository.BusinessDistrictRepository;
import com.delivery.repository.OrderRepository;
import com.delivery.repository.RiderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class BusinessDistrictService {

    private static final Logger log = LoggerFactory.getLogger(BusinessDistrictService.class);

    @Autowired
    private BusinessDistrictRepository businessDistrictRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private RiderRepository riderRepository;

    @Autowired
    private ExceptionService exceptionService;

    private static final double SURGE_THRESHOLD_INTENSITY = 0.8;
    private static final double SURGE_THRESHOLD_CAPACITY = 0.3;

    @Transactional
    public void updateDistrictStats() {
        List<BusinessDistrict> districts = businessDistrictRepository.findAll();

        for (BusinessDistrict district : districts) {
            updateDistrictStats(district);
        }
    }

    @Transactional
    public void updateDistrictStats(BusinessDistrict district) {
        Long districtId = district.getId();

        long totalRiders = riderRepository.countByBusinessDistrictId(districtId);
        long availableRiders = riderRepository.countAvailableByBusinessDistrictId(districtId);
        long busyRiders = riderRepository.countBusyByBusinessDistrictId(districtId);

        long totalOrders = orderRepository.countByBusinessDistrictIdAndStatus(districtId, OrderStatus.DELIVERED)
                + orderRepository.countByBusinessDistrictIdAndStatus(districtId, OrderStatus.PENDING)
                + orderRepository.countByBusinessDistrictIdAndStatus(districtId, OrderStatus.ASSIGNED)
                + orderRepository.countByBusinessDistrictIdAndStatus(districtId, OrderStatus.ACCEPTED)
                + orderRepository.countByBusinessDistrictIdAndStatus(districtId, OrderStatus.PICKING_UP)
                + orderRepository.countByBusinessDistrictIdAndStatus(districtId, OrderStatus.DELIVERING);

        long pendingOrders = orderRepository.countByBusinessDistrictIdAndStatus(districtId, OrderStatus.PENDING);
        long deliveringOrders = orderRepository.countByBusinessDistrictIdAndStatus(districtId, OrderStatus.DELIVERING)
                + orderRepository.countByBusinessDistrictIdAndStatus(districtId, OrderStatus.PICKING_UP)
                + orderRepository.countByBusinessDistrictIdAndStatus(districtId, OrderStatus.ACCEPTED)
                + orderRepository.countByBusinessDistrictIdAndStatus(districtId, OrderStatus.ASSIGNED);
        long completedOrders = orderRepository.countByBusinessDistrictIdAndStatus(districtId, OrderStatus.DELIVERED);

        double orderIntensity = calculateOrderIntensity(pendingOrders, availableRiders);
        double capacityRatio = calculateCapacityRatio(availableRiders, totalRiders);

        district.setTotalRiders((int) totalRiders);
        district.setAvailableRiders((int) availableRiders);
        district.setBusyRiders((int) busyRiders);
        district.setOrdersTotal((int) totalOrders);
        district.setOrdersPending((int) pendingOrders);
        district.setDeliveringOrders((int) deliveringOrders);
        district.setCompletedOrders((int) completedOrders);
        district.setOrderIntensity(orderIntensity);
        district.setCapacityRatio(capacityRatio);

        checkSurgeCondition(district);

        businessDistrictRepository.save(district);
    }

    private double calculateOrderIntensity(long pendingOrders, long availableRiders) {
        if (availableRiders == 0) {
            return pendingOrders > 0 ? 100.0 : 0.0;
        }
        return (double) pendingOrders / availableRiders * 10;
    }

    private double calculateCapacityRatio(long availableRiders, long totalRiders) {
        if (totalRiders == 0) {
            return 0.0;
        }
        return (double) availableRiders / totalRiders;
    }

    @Transactional
    public void checkSurgeCondition(BusinessDistrict district) {
        boolean isSurge = false;
        int surgeLevel = 0;

        double intensity = district.getOrderIntensity() != null ? district.getOrderIntensity() : 0.0;
        double capacity = district.getCapacityRatio() != null ? district.getCapacityRatio() : 1.0;

        long pendingOrders = district.getOrdersPending() != null ? district.getOrdersPending() : 0;
        long deliveringOrders = district.getDeliveringOrders() != null ? district.getDeliveringOrders() : 0;
        long totalRiders = district.getTotalRiders() != null ? district.getTotalRiders() : 0;
        
        long totalActiveOrders = pendingOrders + deliveringOrders;
        double realIntensity = totalRiders > 0 ? (double) totalActiveOrders / totalRiders * 10 : intensity;

        if (realIntensity > 8.0 || capacity < 0.25) {
            isSurge = true;
            surgeLevel = 3;
        } else if (realIntensity > 5.0 || capacity < 0.4) {
            isSurge = true;
            surgeLevel = 2;
        } else if (realIntensity > 2.0 || capacity < 0.6) {
            isSurge = true;
            surgeLevel = 1;
        }

        if (isSurge && !Boolean.TRUE.equals(district.getIsSurge())) {
            district.setIsSurge(true);
            district.setSurgeStartTime(LocalDateTime.now());
            district.setSurgeLevel(surgeLevel);

            exceptionService.createExceptionEvent(
                    ExceptionType.DISTRICT_SURGE,
                    surgeLevel >= 2 ? ExceptionSeverity.HIGH : ExceptionSeverity.MEDIUM,
                    null,
                    null,
                    null,
                    null,
                    district.getId(),
                    district.getName(),
                    String.format("商圈进入爆单状态，等级: %d, 订单强度: %.1f, 运力比: %.2f",
                            surgeLevel, intensity, capacity)
            );

            log.warn("商圈 {} 进入爆单状态，等级: {}", district.getName(), surgeLevel);
        } else if (!isSurge && Boolean.TRUE.equals(district.getIsSurge())) {
            district.setIsSurge(false);
            district.setSurgeStartTime(null);
            district.setSurgeLevel(0);

            log.info("商圈 {} 爆单状态已解除", district.getName());
        } else if (isSurge && district.getSurgeLevel() != null && district.getSurgeLevel() != surgeLevel) {
            district.setSurgeLevel(surgeLevel);
        }
    }

    public Map<String, Object> getHeatmapData() {
        Map<String, Object> heatmapData = new HashMap<>();
        List<BusinessDistrict> districts = businessDistrictRepository.findAll();

        heatmapData.put("totalDistricts", districts.size());
        heatmapData.put("surgeDistricts", businessDistrictRepository.countSurgeDistricts());

        List<Map<String, Object>> districtData = districts.stream()
                .map(district -> {
                    Map<String, Object> data = new HashMap<>();
                    data.put("id", district.getId());
                    data.put("name", district.getName());
                    data.put("centerLat", district.getCenter() != null ? district.getCenter().getLatitude() : null);
                    data.put("centerLng", district.getCenter() != null ? district.getCenter().getLongitude() : null);
                    data.put("radius", district.getRadius());
                    data.put("orderIntensity", district.getOrderIntensity());
                    data.put("capacityRatio", district.getCapacityRatio());
                    data.put("isSurge", district.getIsSurge());
                    data.put("surgeLevel", district.getSurgeLevel());
                    data.put("pendingOrders", district.getOrdersPending());
                    data.put("availableRiders", district.getAvailableRiders());
                    data.put("totalRiders", district.getTotalRiders());
                    return data;
                })
                .collect(java.util.stream.Collectors.toList());

        heatmapData.put("districts", districtData);

        return heatmapData;
    }

    public Map<String, Object> getPerformanceReport(LocalDateTime startTime, LocalDateTime endTime) {
        Map<String, Object> report = new HashMap<>();

        if (startTime == null) {
            startTime = LocalDateTime.now().minusHours(24);
        }
        if (endTime == null) {
            endTime = LocalDateTime.now();
        }

        Double avgDeliveryTime = orderRepository.getAverageDeliveryTime(startTime);
        long totalDelivered = orderRepository.countTotalDeliveredOrders(startTime);
        long onTimeDelivered = orderRepository.countOnTimeDeliveredOrders(startTime);

        double onTimeRate = totalDelivered > 0 ? ((double) onTimeDelivered / totalDelivered) * 100 : 100.0;

        report.put("startTime", startTime);
        report.put("endTime", endTime);
        report.put("averageDeliveryTimeMinutes", avgDeliveryTime != null ? String.format("%.1f", avgDeliveryTime) : "0.0");
        report.put("totalDeliveredOrders", totalDelivered);
        report.put("onTimeDeliveredOrders", onTimeDelivered);
        report.put("onTimeRate", String.format("%.2f%%", onTimeRate));

        List<BusinessDistrict> districts = businessDistrictRepository.findAll();
        List<Map<String, Object>> districtPerformance = districts.stream()
                .map(district -> {
                    Map<String, Object> dp = new HashMap<>();
                    dp.put("districtId", district.getId());
                    dp.put("districtName", district.getName());
                    dp.put("totalOrders", district.getOrdersTotal());
                    dp.put("completedOrders", district.getCompletedOrders());
                    dp.put("isSurge", district.getIsSurge());
                    dp.put("surgeLevel", district.getSurgeLevel());
                    dp.put("onTimeRate", district.getOnTimeRate() != null ? 
                            String.format("%.2f%%", district.getOnTimeRate()) : "100.00%");
                    return dp;
                })
                .collect(java.util.stream.Collectors.toList());

        report.put("districtPerformance", districtPerformance);

        return report;
    }

    public BusinessDistrict createDistrict(String districtNo, String name, Location center, Double radius) {
        BusinessDistrict district = BusinessDistrict.builder()
                .districtNo(districtNo)
                .name(name)
                .center(center)
                .radius(radius)
                .build();

        return businessDistrictRepository.save(district);
    }

    public List<BusinessDistrict> getAllDistricts() {
        return businessDistrictRepository.findAll();
    }

    public BusinessDistrict getDistrictById(Long id) {
        return businessDistrictRepository.findById(id).orElse(null);
    }
}