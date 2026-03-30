package org.example.repository;

import org.example.entity.Forecast;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository for Forecast entity
 */
@Repository
public interface ForecastRepository extends JpaRepository<Forecast, Long> {
    
    @Query("SELECT f FROM Forecast f WHERE f.location.id = :locationId " +
           "AND f.forecastDate BETWEEN :startDate AND :endDate " +
           "ORDER BY f.forecastDate ASC")
    List<Forecast> findByLocationAndDateRange(
            @Param("locationId") Long locationId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
    
    List<Forecast> findByLocationIdAndForecastDateGreaterThanEqualOrderByForecastDateAsc(
            Long locationId,
            LocalDate date
    );
    
    @Query("SELECT f FROM Forecast f WHERE f.location.id = :locationId " +
           "AND f.forecastDate >= CURRENT_DATE " +
           "ORDER BY f.forecastDate ASC")
    List<Forecast> findUpcomingForecast(@Param("locationId") Long locationId);
    
    Optional<Forecast> findByLocationIdAndForecastDate(Long locationId, LocalDate date);
    
    void deleteByLocationIdAndForecastDateLessThan(Long locationId, LocalDate date);
}
