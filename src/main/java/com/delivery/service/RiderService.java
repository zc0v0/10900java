package com.delivery.service;

import com.delivery.entity.BusinessDistrict;
import com.delivery.entity.Location;
import com.delivery.entity.Order;
import com.delivery.entity.Rider;
import com.delivery.entity.RiderStatus;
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
import java.util.Optional;
import java.util.Random;

@Service
public class RiderService {

    private static final Logger log = LoggerFactory.getLogger(RiderService.class);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final Random random = new Random();

    @Autowired
    private RiderRepository riderRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private DispatchService dispatchService;

    @Autowired
    private BusinessDistrictService businessDistrictService;

    @Transactional
    public Rider createRider(Rider rider) {
        if (rider.getRiderNo() == null || rider.getRiderNo().isEmpty()) {
            rider.setRiderNo("R" + LocalDateTime.now().format(DATE_FORMATTER));
        }
        rider = riderRepository.save(rider);
        log.info("创建骑手: {} - {}", rider.getRiderNo(), rider.getName());
        return rider;
    }

    @Transactional
    public Rider recruitRider(String name, String phone, Long districtId, Integer maxCapacity, Double initialScore, RiderStatus status) {
        BusinessDistrict district = businessDistrictService.getDistrictById(districtId);
        if (district == null) {
            throw new IllegalArgumentException("商圈不存在: " + districtId);
        }

        Location riderLocation = new Location(
            district.getCenter().getLatitude() + (random.nextDouble() - 0.5) * 0.02,
            district.getCenter().getLongitude() + (random.nextDouble() - 0.5) * 0.02
        );

        Rider rider = Rider.builder()
            .riderNo("R" + LocalDateTime.now().format(DATE_FORMATTER))
            .name(name)
            .phone(phone != null ? phone : "")
            .businessDistrictId(districtId)
            .businessDistrictName(district.getName())
            .status(status != null ? status : RiderStatus.AVAILABLE)
            .currentLocation(riderLocation)
            .currentOrderCount(0)
            .maxOrderCapacity(maxCapacity != null ? maxCapacity : 5)
            .totalDeliveredOrders(0)
            .totalTimeoutOrders(0)
            .totalDeliveryDistance(0.0)
            .score(initialScore != null ? initialScore : 95.0)
            .rating(4.8)
            .ratingCount(1)
            .onTimeRate(95.0)
            .timeoutsToday(0)
            .reassignmentsToday(0)
            .isCircuitBreakerOpen(false)
            .createTime(LocalDateTime.now())
            .lastActiveTime(LocalDateTime.now())
            .build();

        rider = riderRepository.save(rider);
        log.info("招募新骑手: {} - {} (商圈: {})", rider.getRiderNo(), rider.getName(), district.getName());
        return rider;
    }

    @Transactional
    public boolean fireRider(Long riderId) {
        Optional<Rider> riderOpt = riderRepository.findById(riderId);
        if (!riderOpt.isPresent()) {
            return false;
        }

        Rider rider = riderOpt.get();
        log.info("准备裁员骑手: {} - {}", rider.getRiderNo(), rider.getName());

        if (rider.getCurrentOrderCount() != null && rider.getCurrentOrderCount() > 0) {
            List<Order> riderOrders = orderRepository.findByAssignedRiderId(riderId);
            for (Order order : riderOrders) {
                log.info("订单 {} 从骑手 {} 重新分配", order.getOrderNo(), rider.getName());
                dispatchService.reassignOrder(order);
            }
        }

        riderRepository.delete(rider);
        log.info("已裁员骑手: {} - {}", rider.getRiderNo(), rider.getName());
        return true;
    }

    @Transactional
    public Rider updateRiderStatus(Long riderId, RiderStatus status) {
        return riderRepository.findById(riderId).map(rider -> {
            rider.setStatus(status);
            return riderRepository.save(rider);
        }).orElse(null);
    }

    @Transactional
    public Rider getRiderById(Long id) {
        return riderRepository.findById(id).orElse(null);
    }

    @Transactional
    public Rider getRiderByRiderNo(String riderNo) {
        return riderRepository.findByRiderNo(riderNo).orElse(null);
    }

    public List<Rider> getAllRiders() {
        return riderRepository.findAll();
    }

    public List<Rider> getRidersByDistrictId(Long districtId) {
        return riderRepository.findByBusinessDistrictId(districtId);
    }

    public List<Rider> getAvailableRiders() {
        return riderRepository.findAvailableRiders();
    }

    public List<Rider> getCircuitBreakerRiders() {
        return riderRepository.findCircuitBreakerOpenRiders();
    }

    @Transactional
    public void toggleCircuitBreaker(Long riderId, boolean open) {
        riderRepository.findById(riderId).ifPresent(rider -> {
            rider.setIsCircuitBreakerOpen(open);
            if (open) {
                rider.setStatus(RiderStatus.CIRCUIT_BREAKER);
                log.info("骑手 {} 已进入熔断状态", rider.getName());
                
                if (rider.getCurrentOrderCount() > 0) {
                    List<Order> riderOrders = orderRepository.findByAssignedRiderId(riderId);
                    for (Order order : riderOrders) {
                        dispatchService.reassignOrder(order);
                    }
                }
            } else {
                rider.setStatus(RiderStatus.AVAILABLE);
                log.info("骑手 {} 已从熔断状态恢复", rider.getName());
            }
            riderRepository.save(rider);
        });
    }

    public long countTotalRiders() {
        return riderRepository.count();
    }

    public long countAvailableRiders(Long districtId) {
        return riderRepository.countAvailableByBusinessDistrictId(districtId);
    }

    public long countBusyRiders(Long districtId) {
        return riderRepository.countBusyByBusinessDistrictId(districtId);
    }
}