package com.delivery.repository;

import com.delivery.entity.BusinessDistrict;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BusinessDistrictRepository extends JpaRepository<BusinessDistrict, Long> {
    Optional<BusinessDistrict> findByDistrictNo(String districtNo);
    
    Optional<BusinessDistrict> findByName(String name);
    
    @Query("SELECT bd FROM BusinessDistrict bd WHERE bd.isSurge = true")
    List<BusinessDistrict> findSurgeDistricts();
    
    @Query("SELECT bd FROM BusinessDistrict bd WHERE bd.orderIntensity > :threshold")
    List<BusinessDistrict> findHighIntensityDistricts(@Param("threshold") Double threshold);
    
    @Query("SELECT COUNT(bd) FROM BusinessDistrict bd WHERE bd.isSurge = true")
    long countSurgeDistricts();
}