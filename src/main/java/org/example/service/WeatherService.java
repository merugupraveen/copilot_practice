package org.example.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.dto.*;
import org.example.entity.Forecast;
import org.example.entity.Location;
import org.example.entity.WeatherData;
import org.example.repository.ForecastRepository;
import org.example.repository.LocationRepository;
import org.example.repository.WeatherDataRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

/**
 * WeatherService - Business logic for weather operations
 */
@Slf4j
@RequiredArgsConstructor
@Service
@Transactional
public class WeatherService {
    
    private final LocationRepository locationRepository;
    private final WeatherDataRepository weatherDataRepository;
    private final ForecastRepository forecastRepository;
    private final OpenWeatherMapClient openWeatherMapClient;
    
    /**
     * Get or create a location
     */
    public Location getOrCreateLocation(String city, String country, Double latitude, Double longitude) {
        log.info("Getting or creating location - city: {}, country: {}, lat: {}, lon: {}", 
                 city, country, latitude, longitude);
        
        // Try to find by coordinates first
        if (locationRepository.existsByLatitudeAndLongitude(latitude, longitude)) {
            return locationRepository.findByCity(city)
                    .orElseThrow(() -> new IllegalArgumentException("Location not found"));
        }
        
        // Try to find by city
        Optional<Location> existingLocation = locationRepository.findByCity(city);
        if (existingLocation.isPresent()) {
            return existingLocation.get();
        }
        
        // Create new location
        Location location = new Location();
        location.setCity(city);
        location.setCountry(country != null ? country : "Unknown");
        location.setLatitude(latitude);
        location.setLongitude(longitude);
        
        Location savedLocation = locationRepository.save(location);
        log.info("Created new location: {} with id {}", city, savedLocation.getId());
        return savedLocation;
    }
    
    /**
     * Fetch and save current weather for a location
     */
    public WeatherData fetchAndSaveCurrentWeather(Location location) {
        try {
            log.info("Fetching current weather for location: {}", location.getCity());
            
            CurrentWeatherResponse response = openWeatherMapClient.getCurrentWeather(
                    location.getLatitude(), 
                    location.getLongitude()
            );
            
            if (response == null || response.getWeather() == null || response.getWeather().isEmpty()) {
                throw new IllegalStateException("Invalid response from weather API");
            }
            
            WeatherData weatherData = new WeatherData();
            weatherData.setLocation(location);
            weatherData.setTemperature(response.getMain().getTemp());
            weatherData.setFeelsLike(response.getMain().getFeelsLike());
            weatherData.setHumidity(response.getMain().getHumidity());
            weatherData.setPressure(response.getMain().getPressure());
            weatherData.setWeatherDescription(response.getWeather().get(0).getDescription());
            weatherData.setWeatherIcon(response.getWeather().get(0).getIcon());
            weatherData.setWindSpeed(response.getWind() != null ? response.getWind().getSpeed() : null);
            weatherData.setWindDegree(response.getWind() != null ? response.getWind().getDegree() : null);
            weatherData.setCloudPercentage(response.getClouds() != null ? response.getClouds().getAll() : null);
            weatherData.setVisibility(response.getVisibility().doubleValue());
            weatherData.setMeasurementTime(Instant.ofEpochSecond(response.getDt())
                    .atZone(ZoneId.systemDefault()).toLocalDateTime());
            
            WeatherData saved = weatherDataRepository.save(weatherData);
            log.info("Saved current weather for location: {} (temp: {}°C)", 
                     location.getCity(), saved.getTemperature());
            return saved;
            
        } catch (Exception e) {
            log.error("Error fetching and saving current weather for location: {}", location.getCity(), e);
            throw e;
        }
    }
    
    /**
     * Fetch and save 5-day forecast for a location
     */
    public List<Forecast> fetchAndSaveForecast(Location location) {
        try {
            log.info("Fetching forecast for location: {}", location.getCity());
            
            ForecastResponse response = openWeatherMapClient.getForecast(
                    location.getLatitude(),
                    location.getLongitude()
            );
            
            if (response == null || response.getList() == null || response.getList().isEmpty()) {
                throw new IllegalStateException("Invalid forecast response from weather API");
            }
            
            List<Forecast> forecasts = response.getList().stream()
                    .map(item -> {
                        Forecast forecast = new Forecast();
                        forecast.setLocation(location);
                        forecast.setTemperature(item.getMain().getTemp());
                        forecast.setTemperatureMin(item.getMain().getTempMin());
                        forecast.setTemperatureMax(item.getMain().getTempMax());
                        forecast.setFeelsLike(item.getMain().getFeelsLike());
                        forecast.setHumidity(item.getMain().getHumidity());
                        forecast.setPressure(item.getMain().getPressure());
                        
                        if (item.getWeather() != null && !item.getWeather().isEmpty()) {
                            forecast.setWeatherCondition(item.getWeather().get(0).getMain());
                            forecast.setWeatherDescription(item.getWeather().get(0).getDescription());
                            forecast.setWeatherIcon(item.getWeather().get(0).getIcon());
                        }
                        
                        forecast.setWindSpeed(item.getWind() != null ? item.getWind().getSpeed() : null);
                        forecast.setCloudPercentage(item.getClouds() != null ? item.getClouds().getAll() : null);
                        forecast.setPrecipitationProbability(item.getPop());
                        
                        if (item.getRain() != null) {
                            forecast.setPrecipitationAmount(item.getRain().getThreeHours());
                        }
                        
                        LocalDateTime forecastDateTime = Instant.ofEpochSecond(item.getDt())
                                .atZone(ZoneId.systemDefault()).toLocalDateTime();
                        forecast.setForecastDate(forecastDateTime.toLocalDate());
                        
                        return forecast;
                    })
                    .toList();
            
            List<Forecast> saved = forecastRepository.saveAll(forecasts);
            log.info("Saved {} forecast items for location: {}", saved.size(), location.getCity());
            return saved;
            
        } catch (Exception e) {
            log.error("Error fetching and saving forecast for location: {}", location.getCity(), e);
            throw e;
        }
    }
    
    /**
     * Get historical weather data for a location
     */
    @Transactional(readOnly = true)
    public List<WeatherData> getHistoricalData(Long locationId, LocalDate startDate, LocalDate endDate) {
        log.info("Fetching historical weather data - locationId: {}, from: {}, to: {}", 
                 locationId, startDate, endDate);
        
        LocalDateTime startTime = startDate.atStartOfDay();
        LocalDateTime endTime = endDate.atTime(23, 59, 59);
        
        return weatherDataRepository.findByLocationAndDateRange(locationId, startTime, endTime);
    }
    
    /**
     * Get latest weather for a location
     */
    @Transactional(readOnly = true)
    public Optional<WeatherData> getLatestWeather(Long locationId) {
        return weatherDataRepository.findLatestByLocation(locationId);
    }
    
    /**
     * Get upcoming forecast for a location
     */
    @Transactional(readOnly = true)
    public List<Forecast> getUpcomingForecast(Long locationId) {
        return forecastRepository.findUpcomingForecast(locationId);
    }
    
    /**
     * Get all locations
     */
    @Transactional(readOnly = true)
    public List<Location> getAllLocations() {
        return locationRepository.findAll();
    }
    
    /**
     * Get location by ID
     */
    @Transactional(readOnly = true)
    public Optional<Location> getLocation(Long locationId) {
        return locationRepository.findById(locationId);
    }
    
    /**
     * Delete location and its associated data
     */
    public void deleteLocation(Long locationId) {
        log.info("Deleting location with id: {}", locationId);
        weatherDataRepository.deleteAll(
                weatherDataRepository.findByLocationIdOrderByMeasurementTimeDesc(locationId)
        );
        forecastRepository.deleteAll(
                forecastRepository.findUpcomingForecast(locationId)
        );
        locationRepository.deleteById(locationId);
    }
    
    /**
     * Get all cities in a country
     */
    @Transactional(readOnly = true)
    public List<Location> getCitiesByCountry(String country) {
        log.info("Fetching cities for country: {}", country);
        return locationRepository.findByCountryOrderByCityAsc(country);
    }
    
    /**
     * Get all countries with monitored cities
     */
    @Transactional(readOnly = true)
    public List<String> getAllCountries() {
        log.info("Fetching all countries with monitored cities");
        return locationRepository.findAllDistinctCountries();
    }
}
