package org.example.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Response DTOs for Weather API
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "City information")
public class CityDto {
    @Schema(example = "1")
    private Long id;
    @Schema(example = "London")
    private String city;
    @Schema(example = "GB")
    private String country;
    @Schema(example = "51.5074")
    private Double latitude;
    @Schema(example = "-0.1278")
    private Double longitude;
}

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Current weather response")
public class CurrentWeatherDto {
    @Schema(example = "London")
    private String city;
    @Schema(example = "GB")
    private String country;
    @Schema(example = "15.5")
    private Double temperature;
    @Schema(example = "14.2")
    private Double feelsLike;
    @Schema(example = "72.0")
    private Double humidity;
    @Schema(example = "1013.25")
    private Double pressure;
    @Schema(example = "Partly cloudy")
    private String description;
    @Schema(example = "02d")
    private String icon;
    @Schema(example = "5.5")
    private Double windSpeed;
    @Schema(example = "250")
    private Integer windDegree;
    @Schema(example = "65")
    private Integer cloudPercentage;
    private LocalDateTime measurementTime;
}

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Forecast day item")
public class ForecastDayDto {
    private LocalDate date;
    @Schema(example = "15.5")
    private Double temperature;
    @Schema(example = "10.0")
    private Double temperatureMin;
    @Schema(example = "20.0")
    private Double temperatureMax;
    @Schema(example = "14.2")
    private Double feelsLike;
    @Schema(example = "72.0")
    private Double humidity;
    @Schema(example = "1013.25")
    private Double pressure;
    @Schema(example = "Clouds")
    private String condition;
    @Schema(example = "Partly cloudy")
    private String description;
    @Schema(example = "02d")
    private String icon;
    @Schema(example = "5.5")
    private Double windSpeed;
    @Schema(example = "65")
    private Integer cloudPercentage;
    @Schema(example = "0.2")
    private Double precipitationProbability;
}

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Historical weather data")
public class HistoricalWeatherDto {
    private Long id;
    private String city;
    @Schema(example = "15.5")
    private Double temperature;
    @Schema(example = "72.0")
    private Double humidity;
    @Schema(example = "1013.25")
    private Double pressure;
    @Schema(example = "Partly cloudy")
    private String description;
    private LocalDateTime measurementTime;
}

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Location")
public class LocationDto {
    private Long id;
    @Schema(example = "London")
    private String city;
    @Schema(example = "GB")
    private String country;
    @Schema(example = "51.5074")
    private Double latitude;
    @Schema(example = "-0.1278")
    private Double longitude;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "API Response wrapper")
public class ApiResponse<T> {
    @Schema(example = "true")
    private Boolean success;
    @Schema(example = "Operation completed successfully")
    private String message;
    private T data;
    private String error;
}
