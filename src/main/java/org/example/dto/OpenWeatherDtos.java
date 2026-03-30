package org.example.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTOs for OpenWeatherMap API responses
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
class MainWeatherData {
    private Double temp;
    @JsonProperty("feels_like")
    private Double feelsLike;
    private Double humidity;
    private Double pressure;
    @JsonProperty("temp_min")
    private Double tempMin;
    @JsonProperty("temp_max")
    private Double tempMax;
}

@Data
@NoArgsConstructor
@AllArgsConstructor
class WeatherInfo {
    private String main;
    private String description;
    private String icon;
}

@Data
@NoArgsConstructor
@AllArgsConstructor
class WindInfo {
    private Double speed;
    @JsonProperty("deg")
    private Integer degree;
}

@Data
@NoArgsConstructor
@AllArgsConstructor
class CloudInfo {
    private Integer all;
}

@Data
@NoArgsConstructor
@AllArgsConstructor
class CurrentWeatherResponse {
    private Long dt;
    private MainWeatherData main;
    private java.util.List<WeatherInfo> weather;
    private WindInfo wind;
    private CloudInfo clouds;
    private Double visibility;
    private String name;
    private Integer cod;
}

@Data
@NoArgsConstructor
@AllArgsConstructor
class ForecastItem {
    private Long dt;
    private MainWeatherData main;
    private java.util.List<WeatherInfo> weather;
    private WindInfo wind;
    private CloudInfo clouds;
    private Double pop; // Probability of precipitation
    private RainInfo rain;
    private Integer visibility;
}

@Data
@NoArgsConstructor
@AllArgsConstructor
class RainInfo {
    @JsonProperty("3h")
    private Double threeHours;
}

@Data
@NoArgsConstructor
@AllArgsConstructor
class ForecastResponse {
    private String cod;
    private java.util.List<ForecastItem> list;
}
