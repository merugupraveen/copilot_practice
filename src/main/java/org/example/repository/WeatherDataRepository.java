package org.example.repository;

import org.example.entity.WeatherData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository for WeatherData entity
 */
@Repository
public interface WeatherDataRepository extends JpaRepository<WeatherData, Long> {
    
    @Query("SELECT w FROM WeatherData w WHERE w.location.id = :locationId " +
           "AND w.measurementTime BETWEEN :startTime AND :endTime " +
           "ORDER BY w.measurementTime DESC")
    List<WeatherData> findByLocationAndDateRange(
            @Param("locationId") Long locationId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );
    
    @Query("SELECT w FROM WeatherData w WHERE w.location.id = :locationId " +
           "ORDER BY w.measurementTime DESC LIMIT 1")
    Optional<WeatherData> findLatestByLocation(@Param("locationId") Long locationId);
    
    List<WeatherData> findByLocationIdOrderByMeasurementTimeDesc(Long locationId);
    
    @Query("SELECT COUNT(w) FROM WeatherData w WHERE w.location.id = :locationId")
    long countByLocationId(@Param("locationId") Long locationId);
}
