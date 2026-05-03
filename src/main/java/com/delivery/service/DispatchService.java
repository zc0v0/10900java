package com.delivery.service;

import com.delivery.entity.*;
import com.delivery.repository.OrderRepository;
import com.delivery.repository.RiderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DispatchService {

    private static final Logger log = LoggerFactory.getLogger(DispatchService.class);

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private RiderRepository riderRepository;

    @Autowired
    private PathPlanningService pathPlanningService;

    @Autowired
    private ExceptionService exceptionService;

    @Transactional
    public boolean dispatchOrder(Order order) {
        log.info("开始派单，订单号: {}", order.getOrderNo());

        List<Rider> availableRiders = riderRepository.findAvailableRidersByDistrict(
                order.getBusinessDistrictId());

        if (availableRiders.isEmpty()) {
            log.warn("商圈 {} 无可用骑手，订单 {} 无法派单", 
                    order.getBusinessDistrictName(), order.getOrderNo());
            exceptionService.createExceptionEvent(
                    ExceptionType.CAPACITY_SHORTAGE,
                    ExceptionSeverity.HIGH,
                    order.getId(),
                    order.getOrderNo(),
                    null,
                    null,
                    order.getBusinessDistrictId(),
                    order.getBusinessDistrictName(),
                    "商圈无可用骑手，订单无法派单"
            );
            return false;
        }

        Rider bestRider = selectBestRider(order, availableRiders);

        if (bestRider == null) {
            log.warn("无法找到合适的骑手，订单 {} 无法派单", order.getOrderNo());
            return false;
        }

        assignOrderToRider(order, bestRider);
        log.info("订单 {} 成功派单给骑手 {}", order.getOrderNo(), bestRider.getName());

        return true;
    }

    private Rider selectBestRider(Order order, List<Rider> riders) {
        if (riders.isEmpty()) {
            return null;
        }

        Map<Rider, Double> riderScores = new HashMap<>();

        for (Rider rider : riders) {
            double score = calculateRiderScore(order, rider);
            riderScores.put(rider, score);
        }

        return riderScores.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
    }

    private double calculateRiderScore(Order order, Rider rider) {
        double distanceScore = calculateDistanceScore(order, rider);
        double loadScore = calculateLoadScore(rider);
        double performanceScore = calculatePerformanceScore(rider);
        double urgencyScore = calculateUrgencyScore(order);

        return distanceScore * 0.4 + loadScore * 0.3 + performanceScore * 0.2 + urgencyScore * 0.1;
    }

    private double calculateDistanceScore(Order order, Rider rider) {
        Location riderLocation = rider.getCurrentLocation();
        Location restaurantLocation = order.getRestaurantLocation();

        if (riderLocation == null || restaurantLocation == null) {
            return 50.0;
        }

        double distance = riderLocation.distanceTo(restaurantLocation);

        if (distance < 1.0) {
            return 100.0;
        } else if (distance < 3.0) {
            return 80.0;
        } else if (distance < 5.0) {
            return 60.0;
        } else {
            return Math.max(0, 100 - distance * 10);
        }
    }

    private double calculateLoadScore(Rider rider) {
        int currentLoad = rider.getCurrentOrderCount();
        int maxCapacity = rider.getMaxOrderCapacity();

        if (maxCapacity == 0) {
            return 0;
        }

        double loadRatio = (double) currentLoad / maxCapacity;

        if (loadRatio < 0.3) {
            return 100.0;
        } else if (loadRatio < 0.5) {
            return 80.0;
        } else if (loadRatio < 0.7) {
            return 60.0;
        } else {
            return 30.0;
        }
    }

    private double calculatePerformanceScore(Rider rider) {
        double onTimeRate = rider.getOnTimeRate() != null ? rider.getOnTimeRate() : 100.0;
        double score = rider.getScore() != null ? rider.getScore() : 100.0;

        return onTimeRate * 0.6 + score * 0.4;
    }

    private double calculateUrgencyScore(Order order) {
        if (order.getEstimatedDeliveryTimeLimit() == null) {
            return 50.0;
        }

        LocalDateTime now = LocalDateTime.now();
        long minutesUntilDeadline = java.time.Duration.between(now, 
                order.getEstimatedDeliveryTimeLimit()).toMinutes();

        if (minutesUntilDeadline < 10) {
            return 100.0;
        } else if (minutesUntilDeadline < 20) {
            return 70.0;
        } else if (minutesUntilDeadline < 30) {
            return 50.0;
        } else {
            return 30.0;
        }
    }

    @Transactional
    public void assignOrderToRider(Order order, Rider rider) {
        order.setAssignedRiderId(rider.getId());
        order.setRiderName(rider.getName());
        order.setStatus(OrderStatus.ASSIGNED);
        order.setAcceptTime(LocalDateTime.now());
        orderRepository.save(order);

        rider.setCurrentOrderCount(rider.getCurrentOrderCount() + 1);
        rider.setLastOrderTime(LocalDateTime.now());
        if (rider.getCurrentOrderCount() >= rider.getMaxOrderCapacity()) {
            rider.setStatus(RiderStatus.BUSY);
        }
        riderRepository.save(rider);
    }

    @Transactional
    public boolean reassignOrder(Order order) {
        log.info("开始重新派单，订单号: {}", order.getOrderNo());

        Long currentRiderId = order.getAssignedRiderId();
        order.setReassignedFromRiderId(currentRiderId);
        order.setReassignmentCount(order.getReassignmentCount() + 1);
        order.setStatus(OrderStatus.REASSIGNING);

        if (currentRiderId != null) {
            riderRepository.findById(currentRiderId).ifPresent(rider -> {
                rider.setCurrentOrderCount(Math.max(0, rider.getCurrentOrderCount() - 1));
                if (rider.getCurrentOrderCount() < rider.getMaxOrderCapacity()) {
                    rider.setStatus(RiderStatus.AVAILABLE);
                }
                riderRepository.save(rider);
            });
        }

        order.setAssignedRiderId(null);
        order.setRiderName(null);

        exceptionService.createExceptionEvent(
                ExceptionType.ORDER_REASSIGN_NEEDED,
                ExceptionSeverity.MEDIUM,
                order.getId(),
                order.getOrderNo(),
                currentRiderId,
                null,
                order.getBusinessDistrictId(),
                order.getBusinessDistrictName(),
                "订单需要重新分配"
        );

        orderRepository.save(order);

        return dispatchOrder(order);
    }

    @Transactional
    public void processPendingOrders() {
        List<Order> pendingOrders = orderRepository.findByStatus(OrderStatus.PENDING);

        for (Order order : pendingOrders) {
            try {
                boolean success = dispatchOrder(order);
                if (!success) {
                    log.warn("订单 {} 派单失败，将继续等待", order.getOrderNo());
                }
            } catch (Exception e) {
                log.error("处理订单 {} 时发生错误: {}", order.getOrderNo(), e.getMessage(), e);
            }
        }
    }
}