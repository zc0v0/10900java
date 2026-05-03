package com.delivery.service;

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

import java.util.List;

@Service
public class RiderService {

    private static final Logger log = LoggerFactory.getLogger(RiderService.class);

    @Autowired
    private RiderRepository riderRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private DispatchService dispatchService;

    @Transactional
    public Rider createRider(Rider rider) {
        rider = riderRepository.save(rider);
        log.info("创建骑手: {} - {}", rider.getRiderNo(), rider.getName());
        return rider;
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