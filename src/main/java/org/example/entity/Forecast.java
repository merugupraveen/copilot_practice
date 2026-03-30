package org.example.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Forecast Entity - Stores weather forecast data (5-day forecast)
 */
@Entity
@Table(name = "forecasts", indexes = {
    @Index(name = "idx_location_date", columnList = "location_id, forecast_date"),
    @Index(name = "idx_forecast_date", columnList = "forecast_date")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Forecast {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "location_id", nullable = false)
    private Location location;
    
    @Column(nullable = false, name = "forecast_date")
    private LocalDate forecastDate;
    
    @Column(nullable = false)
    private Double temperature;
    
    @Column(name = "temp_min")
    private Double temperatureMin;
    
    @Column(name = "temp_max")
    private Double temperatureMax;
    
    @Column(name = "feels_like")
    private Double feelsLike;
    
    @Column(nullable = false)
    private Double humidity;
    
    @Column(nullable = false)
    private Double pressure;
    
    @Column(name = "weather_condition", length = 50)
    private String weatherCondition;
    
    @Column(name = "weather_description", length = 255)
    private String weatherDescription;
    
    @Column(name = "weather_icon", length = 50)
    private String weatherIcon;
    
    @Column(name = "wind_speed")
    private Double windSpeed;
    
    @Column(name = "cloud_percentage")
    private Integer cloudPercentage;
    
    @Column(name = "precipitation_probability")
    private Double precipitationProbability;
    
    @Column(name = "precipitation_amount")
    private Double precipitationAmount;
    
    @Column(name = "recorded_at", nullable = false, updatable = false)
    private LocalDateTime recordedAt;
    
    @PrePersist
    protected void onCreate() {
        recordedAt = LocalDateTime.now();
    }
}
