package com.delivery.service;

import com.delivery.entity.*;
import com.delivery.repository.ExceptionEventRepository;
import com.delivery.repository.OrderRepository;
import com.delivery.repository.RiderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class ExceptionService {

    private static final Logger log = LoggerFactory.getLogger(ExceptionService.class);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final AtomicInteger eventCounter = new AtomicInteger(0);

    @Autowired
    private ExceptionEventRepository exceptionEventRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private RiderRepository riderRepository;

    @Autowired
    private DispatchService dispatchService;

    @Transactional
    public ExceptionEvent createExceptionEvent(
            ExceptionType type,
            ExceptionSeverity severity,
            Long orderId,
            String orderNo,
            Long riderId,
            String riderName,
            Long businessDistrictId,
            String businessDistrictName,
            String description) {

        String eventNo = "EVT" + LocalDateTime.now().format(DATE_FORMATTER)
                + String.format("%04d", eventCounter.incrementAndGet());

        ExceptionEvent event = ExceptionEvent.builder()
                .eventNo(eventNo)
                .type(type)
                .severity(severity)
                .orderId(orderId)
                .orderNo(orderNo)
                .riderId(riderId)
                .riderName(riderName)
                .businessDistrictId(businessDistrictId)
                .businessDistrictName(businessDistrictName)
                .description(description)
                .eventTime(LocalDateTime.now())
                .status(ExceptionStatus.OPEN)
                .build();

        event = exceptionEventRepository.save(event);
        log.warn("创建异常事件: {} - {}", type.getDescription(), description);

        return event;
    }

    @Transactional
    public void handleTimeoutOrders() {
        LocalDateTime now = LocalDateTime.now();
        List<Order> timeoutOrders = orderRepository.findTimeoutOrders(OrderStatus.DELIVERING, now);

        for (Order order : timeoutOrders) {
            if (order.getIsTimeout() == null || !order.getIsTimeout()) {
                order.setIsTimeout(true);
                order.setStatus(OrderStatus.TIMEOUT);
                orderRepository.save(order);

                createExceptionEvent(
                        ExceptionType.ORDER_TIMEOUT,
                        ExceptionSeverity.HIGH,
                        order.getId(),
                        order.getOrderNo(),
                        order.getAssignedRiderId(),
                        order.getRiderName(),
                        order.getBusinessDistrictId(),
                        order.getBusinessDistrictName(),
                        "订单超时，预计配送时间已过"
                );

                if (order.getAssignedRiderId() != null) {
                    riderRepository.findById(order.getAssignedRiderId()).ifPresent(rider -> {
                        rider.setTotalTimeoutOrders(
                                rider.getTotalTimeoutOrders() == null ? 1 : rider.getTotalTimeoutOrders() + 1);
                        
                        int totalDelivered = rider.getTotalDeliveredOrders() == null ? 0 : rider.getTotalDeliveredOrders();
                        int totalTimeout = rider.getTotalTimeoutOrders() == null ? 0 : rider.getTotalTimeoutOrders();
                        
                        if (totalDelivered + totalTimeout > 0) {
                            double onTimeRate = ((double) totalDelivered / (totalDelivered + totalTimeout)) * 100;
                            rider.setOnTimeRate(onTimeRate);
                        }
                        
                        riderRepository.save(rider);
                    });
                }
            }
        }
    }

    @Transactional
    public void checkRiderPerformance() {
        double threshold = 70.0;
        int minOrders = 5;

        List<Rider> underperformingRiders = riderRepository.findUnderperformingRiders(threshold, minOrders);

        for (Rider rider : underperformingRiders) {
            if (rider.getOnTimeRate() != null && rider.getOnTimeRate() < 60.0) {
                if (!Boolean.TRUE.equals(rider.getIsCircuitBreakerOpen())) {
                    openCircuitBreaker(rider);
                }
            } else {
                createExceptionEvent(
                        ExceptionType.RIDER_UNDERPERFORM,
                        ExceptionSeverity.MEDIUM,
                        null,
                        null,
                        rider.getId(),
                        rider.getName(),
                        rider.getBusinessDistrictId(),
                        rider.getBusinessDistrictName(),
                        String.format("骑手准时率低于阈值: %.1f%%", rider.getOnTimeRate())
                );
            }
        }
    }

    @Transactional
    public void openCircuitBreaker(Rider rider) {
        rider.setIsCircuitBreakerOpen(true);
        rider.setCircuitBreakerOpenTime(LocalDateTime.now());
        rider.setStatus(RiderStatus.CIRCUIT_BREAKER);

        if (rider.getCurrentOrderCount() > 0) {
            List<Order> riderOrders = orderRepository.findByAssignedRiderId(rider.getId());
            for (Order order : riderOrders) {
                if (order.getStatus() == OrderStatus.ASSIGNED || 
                    order.getStatus() == OrderStatus.ACCEPTED ||
                    order.getStatus() == OrderStatus.PICKING_UP ||
                    order.getStatus() == OrderStatus.DELIVERING) {
                    
                    dispatchService.reassignOrder(order);
                }
            }
        }

        riderRepository.save(rider);

        createExceptionEvent(
                ExceptionType.RIDER_CIRCUIT_BREAKER,
                ExceptionSeverity.HIGH,
                null,
                null,
                rider.getId(),
                rider.getName(),
                rider.getBusinessDistrictId(),
                rider.getBusinessDistrictName(),
                String.format("骑手熔断，准时率: %.1f%%", rider.getOnTimeRate())
        );

        log.warn("骑手 {} 已进入熔断状态", rider.getName());
    }

    @Transactional
    public void closeCircuitBreaker(Rider rider) {
        rider.setIsCircuitBreakerOpen(false);
        rider.setCircuitBreakerOpenTime(null);
        rider.setStatus(RiderStatus.AVAILABLE);
        rider.setOnTimeRate(85.0);
        rider.setScore(80.0);
        
        riderRepository.save(rider);
        log.info("骑手 {} 已从熔断状态恢复", rider.getName());
    }

    @Transactional
    public void checkCircuitBreakerRecovery() {
        List<Rider> circuitBreakerRiders = riderRepository.findCircuitBreakerOpenRiders();
        LocalDateTime now = LocalDateTime.now();

        for (Rider rider : circuitBreakerRiders) {
            if (rider.getCircuitBreakerOpenTime() != null) {
                long minutesOpen = java.time.Duration.between(
                        rider.getCircuitBreakerOpenTime(), now).toMinutes();
                
                if (minutesOpen >= 10) {
                    closeCircuitBreaker(rider);
                }
            }
        }
    }

    @Transactional
    public void resolveEvent(Long eventId) {
        exceptionEventRepository.findById(eventId).ifPresent(event -> {
            event.setStatus(ExceptionStatus.RESOLVED);
            event.setResolveTime(LocalDateTime.now());
            exceptionEventRepository.save(event);
            log.info("异常事件 {} 已解决", event.getId());
        });
    }

    public long getOpenExceptionCount() {
        return exceptionEventRepository.countOpenEvents();
    }

    public List<ExceptionEvent> getRecentEvents(int minutes) {
        LocalDateTime startTime = LocalDateTime.now().minusMinutes(minutes);
        return exceptionEventRepository.findRecentEvents(startTime);
    }
}