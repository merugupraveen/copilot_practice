package org.example.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.exception.InvalidCityException;
import org.example.exception.WeatherApiException;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Weather REST API Controller
 * Provides endpoints for current weather, forecasts, and historical data
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/weather")
@RequiredArgsConstructor
@Tag(name = "Weather API", description = "Weather data management and retrieval endpoints")
public class WeatherController {
    
    private final WeatherService weatherService;
    
    /**
     * Get current weather for a city
     */
    @GetMapping("/current")
    @Operation(summary = "Get current weather", description = "Retrieve current weather data for a specific city")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved current weather",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = CurrentWeatherDto.class))),
        @ApiResponse(responseCode = "400", description = "Invalid parameters"),
        @ApiResponse(responseCode = "404", description = "Location not found"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<ApiResponse<CurrentWeatherDto>> getCurrentWeather(
            @Parameter(description = "City name", example = "London", required = true)
            @RequestParam String city,
            @Parameter(description = "Country code (optional)", example = "GB")
            @RequestParam(required = false) String country) {
        
        // Input validation
        if (city == null || city.trim().isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>(false, "Invalid request", null, "City parameter is required and cannot be empty"));
        }
        
        try {
            log.info("Fetching current weather for city: {}", city);
            
            // For demo: use hardcoded coordinates (in production, use geocoding API)
            Double latitude = getLatitudeByCity(city);
            Double longitude = getLongitudeByCity(city);
            
            Location location = weatherService.getOrCreateLocation(city, country, latitude, longitude);
            WeatherData weatherData = weatherService.fetchAndSaveCurrentWeather(location);
            
            CurrentWeatherDto dto = mapToCurrentWeatherDto(location, weatherData);
            return ResponseEntity.ok(new ApiResponse<>(true, "Current weather retrieved successfully", dto, null));
            
        } catch (InvalidCityException e) {
            log.warn("Invalid city requested: {}", city, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(false, "City not found", null, e.getMessage()));
        } catch (WeatherApiException e) {
            log.error("Weather API error for city: {}", city, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(false, "Weather API unavailable", null, e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error fetching current weather for city: {}", city, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(false, "Error fetching weather", null, "An unexpected error occurred"));
        }
    }
    
    /**
     * Get 5-day forecast for a city
     */
    @GetMapping("/forecast")
    @Operation(summary = "Get 5-day forecast", description = "Retrieve 5-day weather forecast for a specific city")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved forecast",
                content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = ForecastDayDto.class)))),
        @ApiResponse(responseCode = "400", description = "Invalid parameters"),
        @ApiResponse(responseCode = "404", description = "Location not found"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<ApiResponse<List<ForecastDayDto>>> getForecast(
            @Parameter(description = "City name", example = "London", required = true)
            @RequestParam String city,
            @Parameter(description = "Country code (optional)", example = "GB")
            @RequestParam(required = false) String country) {
        
        try {
            log.info("Fetching forecast for city: {}", city);
            
            Double latitude = getLatitudeByCity(city);
            Double longitude = getLongitudeByCity(city);
            
            Location location = weatherService.getOrCreateLocation(city, country, latitude, longitude);
            List<Forecast> forecasts = weatherService.fetchAndSaveForecast(location);
            
            List<ForecastDayDto> dtos = forecasts.stream()
                    .map(f -> mapToForecastDayDto(f))
                    .collect(Collectors.toList());
            
            return ResponseEntity.ok(new ApiResponse<>(true, "Forecast retrieved successfully", dtos, null));
            
        } catch (Exception e) {
            log.error("Error fetching forecast", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(false, "Error fetching forecast", null, e.getMessage()));
        }
    }
    
    /**
     * Get historical weather data for a location
     */
    @GetMapping("/historical")
    @Operation(summary = "Get historical weather data", description = "Retrieve historical weather data for a location within a date range")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved historical data",
                content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = HistoricalWeatherDto.class)))),
        @ApiResponse(responseCode = "400", description = "Invalid parameters"),
        @ApiResponse(responseCode = "404", description = "Location not found"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<ApiResponse<List<HistoricalWeatherDto>>> getHistoricalData(
            @Parameter(description = "Location ID", example = "1", required = true)
            @RequestParam Long locationId,
            @Parameter(description = "Start date (YYYY-MM-DD)", example = "2026-03-01")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @Parameter(description = "End date (YYYY-MM-DD)", example = "2026-03-30")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        
        try {
            LocalDate startDate = from != null ? from : LocalDate.now().minusDays(7);
            LocalDate endDate = to != null ? to : LocalDate.now();
            
            log.info("Fetching historical weather - locationId: {}, from: {}, to: {}", 
                     locationId, startDate, endDate);
            
            List<WeatherData> weatherDataList = weatherService.getHistoricalData(locationId, startDate, endDate);
            
            // Get location for city name
            Location location = weatherService.getLocation(locationId)
                    .orElseThrow(() -> new IllegalArgumentException("Location not found"));
            
            List<HistoricalWeatherDto> dtos = weatherDataList.stream()
                    .map(w -> mapToHistoricalWeatherDto(location, w))
                    .collect(Collectors.toList());
            
            return ResponseEntity.ok(new ApiResponse<>(true, "Historical data retrieved successfully", dtos, null));
            
        } catch (Exception e) {
            log.error("Error fetching historical data", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(false, "Error fetching historical data", null, e.getMessage()));
        }
    }
    
    /**
     * Get all monitored locations
     */
    @GetMapping("/locations")
    @Operation(summary = "Get all locations", description = "Retrieve all monitored locations")
    public ResponseEntity<ApiResponse<List<LocationDto>>> getAllLocations() {
        try {
            log.info("Fetching all locations");
            List<LocationDto> dtos = weatherService.getAllLocations().stream()
                    .map(this::mapToLocationDto)
                    .collect(Collectors.toList());
            
            return ResponseEntity.ok(new ApiResponse<>(true, "Locations retrieved successfully", dtos, null));
            
        } catch (Exception e) {
            log.error("Error fetching locations", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(false, "Error fetching locations", null, e.getMessage()));
        }
    }
    
    /**
     * Add a new location to monitor
     */
    @PostMapping("/locations")
    @Operation(summary = "Add location", description = "Add a new location to monitor")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Location created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid parameters"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<ApiResponse<LocationDto>> addLocation(
            @Parameter(description = "City name", example = "Paris", required = true)
            @RequestParam String city,
            @Parameter(description = "Country code", example = "FR", required = true)
            @RequestParam String country,
            @Parameter(description = "Latitude", example = "48.8566", required = true)
            @RequestParam Double latitude,
            @Parameter(description = "Longitude", example = "2.3522", required = true)
            @RequestParam Double longitude) {
        
        try {
            log.info("Adding new location - city: {}, country: {}", city, country);
            Location location = weatherService.getOrCreateLocation(city, country, latitude, longitude);
            LocationDto dto = mapToLocationDto(location);
            
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ApiResponse<>(true, "Location created successfully", dto, null));
            
        } catch (Exception e) {
            log.error("Error adding location", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(false, "Error adding location", null, e.getMessage()));
        }
    }
    
    /**
     * Delete a location
     */
    @DeleteMapping("/locations/{locationId}")
    @Operation(summary = "Delete location", description = "Delete a monitored location and its data")
    public ResponseEntity<ApiResponse<Void>> deleteLocation(
            @Parameter(description = "Location ID", example = "1", required = true)
            @PathVariable Long locationId) {
        
        try {
            log.info("Deleting location: {}", locationId);
            weatherService.deleteLocation(locationId);
            
            return ResponseEntity.ok(new ApiResponse<>(true, "Location deleted successfully", null, null));
            
        } catch (Exception e) {
            log.error("Error deleting location", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(false, "Error deleting location", null, e.getMessage()));
        }
    }
    
    /**
     * Get cities by country
     */
    @GetMapping("/countries/{country}/cities")
    @Operation(summary = "Get cities by country", description = "Retrieve all monitored cities for a specific country")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved cities",
                content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = CityDto.class)))),
        @ApiResponse(responseCode = "400", description = "Invalid country code"),
        @ApiResponse(responseCode = "404", description = "No cities found for country"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<ApiResponse<List<CityDto>>> getCitiesByCountry(
            @Parameter(description = "Country code (ISO 3166-1 alpha-2)", example = "GB", required = true)
            @PathVariable String country) {
        
        try {
            log.info("Fetching cities for country: {}", country);
            
            List<CityDto> cities = weatherService.getCitiesByCountry(country).stream()
                    .map(location -> new CityDto(
                            location.getId(),
                            location.getCity(),
                            location.getCountry(),
                            location.getLatitude(),
                            location.getLongitude()
                    ))
                    .collect(Collectors.toList());
            
            if (cities.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new ApiResponse<>(false, "No cities found for country: " + country, cities, null));
            }
            
            return ResponseEntity.ok(new ApiResponse<>(true, "Cities retrieved successfully for country: " + country, cities, null));
            
        } catch (Exception e) {
            log.error("Error fetching cities for country: {}", country, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(false, "Error fetching cities", null, e.getMessage()));
        }
    }
    
    /**
     * Get all countries with monitored cities
     */
    @GetMapping("/countries")
    @Operation(summary = "Get all countries", description = "Retrieve all countries that have monitored cities")
    public ResponseEntity<ApiResponse<List<String>>> getAllCountries() {
        try {
            log.info("Fetching all countries with monitored cities");
            
            List<String> countries = weatherService.getAllCountries();
            
            if (countries.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new ApiResponse<>(false, "No countries with monitored cities found", countries, null));
            }
            
            return ResponseEntity.ok(new ApiResponse<>(true, "Countries retrieved successfully", countries, null));
            
        } catch (Exception e) {
            log.error("Error fetching countries", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(false, "Error fetching countries", null, e.getMessage()));
        }
    }
    
    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    @Operation(summary = "Health check", description = "Check if the weather API is running")
    public ResponseEntity<ApiResponse<String>> health() {
        return ResponseEntity.ok(new ApiResponse<>(true, "Weather API is running", "OK", null));
    }
    
    // --- Helper Methods ---
    
    private CurrentWeatherDto mapToCurrentWeatherDto(Location location, WeatherData weatherData) {
        CurrentWeatherDto dto = new CurrentWeatherDto();
        dto.setCity(location.getCity());
        dto.setCountry(location.getCountry());
        dto.setTemperature(weatherData.getTemperature());
        dto.setFeelsLike(weatherData.getFeelsLike());
        dto.setHumidity(weatherData.getHumidity());
        dto.setPressure(weatherData.getPressure());
        dto.setDescription(weatherData.getWeatherDescription());
        dto.setIcon(weatherData.getWeatherIcon());
        dto.setWindSpeed(weatherData.getWindSpeed());
        dto.setWindDegree(weatherData.getWindDegree());
        dto.setCloudPercentage(weatherData.getCloudPercentage());
        dto.setMeasurementTime(weatherData.getMeasurementTime());
        return dto;
    }
    
    private ForecastDayDto mapToForecastDayDto(Forecast forecast) {
        ForecastDayDto dto = new ForecastDayDto();
        dto.setDate(forecast.getForecastDate());
        dto.setTemperature(forecast.getTemperature());
        dto.setTemperatureMin(forecast.getTemperatureMin());
        dto.setTemperatureMax(forecast.getTemperatureMax());
        dto.setFeelsLike(forecast.getFeelsLike());
        dto.setHumidity(forecast.getHumidity());
        dto.setPressure(forecast.getPressure());
        dto.setCondition(forecast.getWeatherCondition());
        dto.setDescription(forecast.getWeatherDescription());
        dto.setIcon(forecast.getWeatherIcon());
        dto.setWindSpeed(forecast.getWindSpeed());
        dto.setCloudPercentage(forecast.getCloudPercentage());
        dto.setPrecipitationProbability(forecast.getPrecipitationProbability());
        return dto;
    }
    
    private HistoricalWeatherDto mapToHistoricalWeatherDto(Location location, WeatherData weatherData) {
        HistoricalWeatherDto dto = new HistoricalWeatherDto();
        dto.setId(weatherData.getId());
        dto.setCity(location.getCity());
        dto.setTemperature(weatherData.getTemperature());
        dto.setHumidity(weatherData.getHumidity());
        dto.setPressure(weatherData.getPressure());
        dto.setDescription(weatherData.getWeatherDescription());
        dto.setMeasurementTime(weatherData.getMeasurementTime());
        return dto;
    }
    
    private LocationDto mapToLocationDto(Location location) {
        LocationDto dto = new LocationDto();
        dto.setId(location.getId());
        dto.setCity(location.getCity());
        dto.setCountry(location.getCountry());
        dto.setLatitude(location.getLatitude());
        dto.setLongitude(location.getLongitude());
        dto.setCreatedAt(location.getCreatedAt());
        dto.setUpdatedAt(location.getUpdatedAt());
        return dto;
    }
    
    // Mock geocoding helper methods (in production, use a real geocoding API)
    private Double getLatitudeByCity(String city) {
        return switch(city.toLowerCase()) {
            case "london" -> 51.5074;
            case "paris" -> 48.8566;
            case "new york" -> 40.7128;
            case "tokyo" -> 35.6762;
            case "sydney" -> -33.8688;
            default -> 51.5074; // Default to London
        };
    }
    
    private Double getLongitudeByCity(String city) {
        return switch(city.toLowerCase()) {
            case "london" -> -0.1278;
            case "paris" -> 2.3522;
            case "new york" -> -74.0060;
            case "tokyo" -> 139.6503;
            case "sydney" -> 151.2093;
            default -> -0.1278; // Default to London
        };
    }
}
