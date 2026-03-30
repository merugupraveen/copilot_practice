package org.example.repository;

import org.example.entity.Location;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * Repository for Location entity
 */
@Repository
public interface LocationRepository extends JpaRepository<Location, Long> {
    Optional<Location> findByCity(String city);
    Optional<Location> findByCityAndCountry(String city, String country);
    boolean existsByLatitudeAndLongitude(Double latitude, Double longitude);
    
    /**
     * Find all locations by country
     */
    List<Location> findByCountryOrderByCityAsc(String country);
    
    /**
     * Get all distinct countries that have locations
     */
    @Query("SELECT DISTINCT l.country FROM Location l ORDER BY l.country ASC")
    List<String> findAllDistinctCountries();
    
    /**
     * Count locations by country
     */
    long countByCountry(String country);
}
