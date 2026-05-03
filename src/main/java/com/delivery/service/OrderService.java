package com.delivery.service;

import com.delivery.entity.Order;
import com.delivery.entity.OrderStatus;
import com.delivery.entity.Rider;
import com.delivery.repository.OrderRepository;
import com.delivery.repository.RiderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private RiderRepository riderRepository;

    @Autowired
    private PathPlanningService pathPlanningService;

    @Transactional
    public Order createOrder(Order order) {
        int estimatedTime = pathPlanningService.calculateOrderEstimatedTime(order);
        order.setEstimatedDeliveryTime(estimatedTime);
        
        order.setStatus(OrderStatus.PENDING);
        order = orderRepository.save(order);
        
        log.info("创建订单: {}", order.getOrderNo());
        
        return order;
    }

    @Transactional
    public Order updateOrderStatus(Long orderId, OrderStatus newStatus) {
        return orderRepository.findById(orderId).map(order -> {
            OrderStatus oldStatus = order.getStatus();
            
            if (oldStatus == newStatus) {
                return order;
            }
            
            order.setStatus(newStatus);
            
            switch (newStatus) {
                case ACCEPTED:
                    order.setAcceptTime(LocalDateTime.now());
                    break;
                case DELIVERING:
                    order.setPickupTime(LocalDateTime.now());
                    break;
                case DELIVERED:
                    order.setDeliveryTime(LocalDateTime.now());
                    if (order.getCreateTime() != null) {
                        long minutes = java.time.Duration.between(
                                order.getCreateTime(), order.getDeliveryTime()).toMinutes();
                        order.setActualDeliveryTime((double) minutes);
                    }
                    if (order.getAssignedRiderId() != null) {
                        riderRepository.findById(order.getAssignedRiderId()).ifPresent(rider -> {
                            rider.setCurrentOrderCount(Math.max(0, rider.getCurrentOrderCount() - 1));
                            rider.setTotalDeliveredOrders(
                                    rider.getTotalDeliveredOrders() == null ? 1 : rider.getTotalDeliveredOrders() + 1);
                            
                            if (rider.getCurrentOrderCount() < rider.getMaxOrderCapacity()) {
                                rider.setStatus(com.delivery.entity.RiderStatus.AVAILABLE);
                            }
                            
                            int totalDelivered = rider.getTotalDeliveredOrders() == null ? 0 : rider.getTotalDeliveredOrders();
                            int totalTimeout = rider.getTotalTimeoutOrders() == null ? 0 : rider.getTotalTimeoutOrders();
                            
                            if (totalDelivered + totalTimeout > 0) {
                                double onTimeRate = ((double) totalDelivered / (totalDelivered + totalTimeout)) * 100;
                                rider.setOnTimeRate(onTimeRate);
                            }
                            
                            riderRepository.save(rider);
                        });
                    }
                    break;
                case CANCELLED:
                    if (order.getAssignedRiderId() != null) {
                        riderRepository.findById(order.getAssignedRiderId()).ifPresent(rider -> {
                            rider.setCurrentOrderCount(Math.max(0, rider.getCurrentOrderCount() - 1));
                            if (rider.getCurrentOrderCount() < rider.getMaxOrderCapacity()) {
                                rider.setStatus(com.delivery.entity.RiderStatus.AVAILABLE);
                            }
                            riderRepository.save(rider);
                        });
                    }
                    break;
                default:
                    break;
            }
            
            log.info("订单 {} 状态更新: {} -> {}", order.getOrderNo(), oldStatus, newStatus);
            
            return orderRepository.save(order);
        }).orElse(null);
    }

    @Transactional
    public Order getOrderById(Long id) {
        return orderRepository.findById(id).orElse(null);
    }

    @Transactional
    public Order getOrderByOrderNo(String orderNo) {
        return orderRepository.findByOrderNo(orderNo).orElse(null);
    }

    public List<Order> getPendingOrders() {
        return orderRepository.findByStatus(OrderStatus.PENDING);
    }

    public List<Order> getActiveOrders() {
        return orderRepository.findRecentOrders(LocalDateTime.now().minusHours(2));
    }

    public List<Order> getOrdersByRiderId(Long riderId) {
        return orderRepository.findByAssignedRiderId(riderId);
    }

    public List<Order> getOrdersByBusinessDistrictId(Long districtId) {
        return orderRepository.findByBusinessDistrictId(districtId);
    }

    public long countOrdersByStatus(OrderStatus status) {
        return orderRepository.countByStatus(status);
    }

    @Transactional
    public void simulateOrderProgress() {
        List<Order> activeOrders = orderRepository.findRecentOrders(LocalDateTime.now().minusHours(24));
        
        for (Order order : activeOrders) {
            OrderStatus currentStatus = order.getStatus();
            OrderStatus nextStatus = getNextStatus(currentStatus);
            
            if (nextStatus != null && Math.random() < 0.3) {
                updateOrderStatus(order.getId(), nextStatus);
            }
        }
    }

    private OrderStatus getNextStatus(OrderStatus currentStatus) {
        switch (currentStatus) {
            case ASSIGNED:
                return OrderStatus.ACCEPTED;
            case ACCEPTED:
                return OrderStatus.PICKING_UP;
            case PICKING_UP:
                return OrderStatus.DELIVERING;
            case DELIVERING:
                return Math.random() < 0.95 ? OrderStatus.DELIVERED : OrderStatus.TIMEOUT;
            default:
                return null;
        }
    }
}