package com.delivery.repository;

import com.delivery.entity.Order;
import com.delivery.entity.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    Optional<Order> findByOrderNo(String orderNo);
    
    List<Order> findByStatus(OrderStatus status);
    
    List<Order> findByBusinessDistrictId(Long businessDistrictId);
    
    List<Order> findByAssignedRiderId(Long riderId);
    
    List<Order> findByStatusAndBusinessDistrictId(OrderStatus status, Long businessDistrictId);
    
    @Query("SELECT o FROM Order o WHERE o.status = :status AND o.estimatedDeliveryTimeLimit < :now")
    List<Order> findTimeoutOrders(@Param("status") OrderStatus status, @Param("now") LocalDateTime now);
    
    @Query("SELECT COUNT(o) FROM Order o WHERE o.status = :status")
    long countByStatus(@Param("status") OrderStatus status);
    
    @Query("SELECT COUNT(o) FROM Order o WHERE o.businessDistrictId = :districtId AND o.status = :status")
    long countByBusinessDistrictIdAndStatus(@Param("districtId") Long districtId, @Param("status") OrderStatus status);
    
    @Query("SELECT o FROM Order o WHERE o.createTime >= :startTime ORDER BY o.createTime DESC")
    List<Order> findRecentOrders(@Param("startTime") LocalDateTime startTime);
    
    @Query("SELECT AVG(o.actualDeliveryTime) FROM Order o WHERE o.status = 'DELIVERED' AND o.createTime >= :startTime")
    Double getAverageDeliveryTime(@Param("startTime") LocalDateTime startTime);
    
    @Query("SELECT COUNT(o) FROM Order o WHERE o.status = 'DELIVERED' AND o.isTimeout = false AND o.createTime >= :startTime")
    long countOnTimeDeliveredOrders(@Param("startTime") LocalDateTime startTime);
    
    @Query("SELECT COUNT(o) FROM Order o WHERE o.status = 'DELIVERED' AND o.createTime >= :startTime")
    long countTotalDeliveredOrders(@Param("startTime") LocalDateTime startTime);
}