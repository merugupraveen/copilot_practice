package org.example.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * WeatherData Entity - Stores historical weather records for each location
 */
@Entity
@Table(name = "weather_data", indexes = {
    @Index(name = "idx_location_timestamp", columnList = "location_id, measurement_time"),
    @Index(name = "idx_measurement_time", columnList = "measurement_time")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WeatherData {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "location_id", nullable = false)
    private Location location;
    
    @Column(nullable = false)
    private Double temperature;
    
    @Column(name = "feels_like")
    private Double feelsLike;
    
    @Column(nullable = false)
    private Double humidity;
    
    @Column(nullable = false)
    private Double pressure;
    
    @Column(name = "weather_description", length = 255)
    private String weatherDescription;
    
    @Column(name = "weather_icon", length = 50)
    private String weatherIcon;
    
    @Column(name = "wind_speed")
    private Double windSpeed;
    
    @Column(name = "wind_degree")
    private Integer windDegree;
    
    @Column(name = "cloud_percentage")
    private Integer cloudPercentage;
    
    @Column(nullable = false)
    private Double visibility;
    
    @Column(nullable = false, name = "measurement_time")
    private LocalDateTime measurementTime;
    
    @Column(name = "recorded_at", nullable = false, updatable = false)
    private LocalDateTime recordedAt;
    
    @PrePersist
    protected void onCreate() {
        recordedAt = LocalDateTime.now();
    }
}
