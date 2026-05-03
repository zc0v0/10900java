package com.delivery.repository;

import com.delivery.entity.ExceptionEvent;
import com.delivery.entity.ExceptionStatus;
import com.delivery.entity.ExceptionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ExceptionEventRepository extends JpaRepository<ExceptionEvent, Long> {
    List<ExceptionEvent> findByStatus(ExceptionStatus status);
    
    List<ExceptionEvent> findByType(ExceptionType type);
    
    List<ExceptionEvent> findByOrderId(Long orderId);
    
    List<ExceptionEvent> findByRiderId(Long riderId);
    
    List<ExceptionEvent> findByBusinessDistrictId(Long businessDistrictId);
    
    @Query("SELECT e FROM ExceptionEvent e WHERE e.eventTime >= :startTime ORDER BY e.eventTime DESC")
    List<ExceptionEvent> findRecentEvents(@Param("startTime") LocalDateTime startTime);
    
    @Query("SELECT COUNT(e) FROM ExceptionEvent e WHERE e.status = 'OPEN'")
    long countOpenEvents();
    
    @Query("SELECT COUNT(e) FROM ExceptionEvent e WHERE e.type = :type AND e.eventTime >= :startTime")
    long countByTypeAndTime(@Param("type") ExceptionType type, @Param("startTime") LocalDateTime startTime);
}