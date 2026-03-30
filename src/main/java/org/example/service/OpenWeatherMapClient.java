package org.example.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.dto.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * OpenWeatherMap API Client - Handles communication with OpenWeatherMap API
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class OpenWeatherMapClient {
    
    private final RestTemplate restTemplate;
    
    @Value("${weather.api.key}")
    private String apiKey;
    
    @Value("${weather.api.base-url}")
    private String baseUrl;
    
    /**
     * Fetch current weather for a location
     */
    public CurrentWeatherResponse getCurrentWeather(Double latitude, Double longitude) {
        try {
            String url = UriComponentsBuilder.fromHttpUrl(baseUrl + "/weather")
                    .queryParam("lat", latitude)
                    .queryParam("lon", longitude)
                    .queryParam("appid", apiKey)
                    .queryParam("units", "metric")
                    .toUriString();
            
            log.info("Fetching current weather from OpenWeatherMap - lat: {}, lon: {}", latitude, longitude);
            CurrentWeatherResponse response = restTemplate.getForObject(url, CurrentWeatherResponse.class);
            
            if (response == null) {
                log.warn("Null response from OpenWeatherMap for current weather");
                return null;
            }
            
            log.debug("Successfully fetched current weather: {}", response.getName());
            return response;
            
        } catch (RestClientException e) {
            log.error("Error fetching current weather from OpenWeatherMap", e);
            throw new IllegalStateException("Failed to fetch current weather from OpenWeatherMap", e);
        }
    }
    
    /**
     * Fetch 5-day forecast for a location
     */
    public ForecastResponse getForecast(Double latitude, Double longitude) {
        try {
            String url = UriComponentsBuilder.fromHttpUrl(baseUrl + "/forecast")
                    .queryParam("lat", latitude)
                    .queryParam("lon", longitude)
                    .queryParam("appid", apiKey)
                    .queryParam("units", "metric")
                    .queryParam("cnt", 40) // 5 days * 8 forecasts per day (every 3 hours)
                    .toUriString();
            
            log.info("Fetching forecast from OpenWeatherMap - lat: {}, lon: {}", latitude, longitude);
            ForecastResponse response = restTemplate.getForObject(url, ForecastResponse.class);
            
            if (response == null) {
                log.warn("Null response from OpenWeatherMap for forecast");
                return null;
            }
            
            log.debug("Successfully fetched forecast with {} items", response.getList().size());
            return response;
            
        } catch (RestClientException e) {
            log.error("Error fetching forecast from OpenWeatherMap", e);
            throw new IllegalStateException("Failed to fetch forecast from OpenWeatherMap", e);
        }
    }
}
