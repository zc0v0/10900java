package com.delivery.repository;

import com.delivery.entity.Rider;
import com.delivery.entity.RiderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RiderRepository extends JpaRepository<Rider, Long> {
    Optional<Rider> findByRiderNo(String riderNo);
    
    List<Rider> findByStatus(RiderStatus status);
    
    List<Rider> findByBusinessDistrictId(Long businessDistrictId);
    
    List<Rider> findByStatusAndBusinessDistrictId(RiderStatus status, Long businessDistrictId);
    
    @Query("SELECT r FROM Rider r WHERE r.status = 'AVAILABLE' AND r.isCircuitBreakerOpen = false AND r.currentOrderCount < r.maxOrderCapacity")
    List<Rider> findAvailableRiders();
    
    @Query("SELECT r FROM Rider r WHERE r.businessDistrictId = :districtId AND r.status = 'AVAILABLE' AND r.isCircuitBreakerOpen = false AND r.currentOrderCount < r.maxOrderCapacity ORDER BY r.score DESC")
    List<Rider> findAvailableRidersByDistrict(@Param("districtId") Long districtId);
    
    @Query("SELECT COUNT(r) FROM Rider r WHERE r.businessDistrictId = :districtId")
    long countByBusinessDistrictId(@Param("districtId") Long districtId);
    
    @Query("SELECT COUNT(r) FROM Rider r WHERE r.businessDistrictId = :districtId AND r.status = 'AVAILABLE' AND r.isCircuitBreakerOpen = false")
    long countAvailableByBusinessDistrictId(@Param("districtId") Long districtId);
    
    @Query("SELECT COUNT(r) FROM Rider r WHERE r.businessDistrictId = :districtId AND r.status = 'BUSY'")
    long countBusyByBusinessDistrictId(@Param("districtId") Long districtId);
    
    @Query("SELECT r FROM Rider r WHERE r.onTimeRate < :threshold AND r.totalDeliveredOrders > :minOrders")
    List<Rider> findUnderperformingRiders(@Param("threshold") Double threshold, @Param("minOrders") Integer minOrders);
    
    @Query("SELECT r FROM Rider r WHERE r.isCircuitBreakerOpen = true")
    List<Rider> findCircuitBreakerOpenRiders();
}