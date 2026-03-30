package org.example.controller;

import org.example.dto.*;
import org.example.entity.Location;
import org.example.entity.WeatherData;
import org.example.service.WeatherService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(WeatherController.class)
@DisplayName("WeatherController Tests")
class WeatherControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private WeatherService weatherService;
    
    private Location testLocation;
    private WeatherData testWeatherData;
    
    @BeforeEach
    void setUp() {
        testLocation = new Location();
        testLocation.setId(1L);
        testLocation.setCity("London");
        testLocation.setCountry("GB");
        testLocation.setLatitude(51.5074);
        testLocation.setLongitude(-0.1278);
        testLocation.setCreatedAt(LocalDateTime.now());
        testLocation.setUpdatedAt(LocalDateTime.now());
        
        testWeatherData = new WeatherData();
        testWeatherData.setId(1L);
        testWeatherData.setLocation(testLocation);
        testWeatherData.setTemperature(15.5);
        testWeatherData.setFeelsLike(14.2);
        testWeatherData.setHumidity(72.0);
        testWeatherData.setPressure(1013.25);
        testWeatherData.setWeatherDescription("Partly cloudy");
        testWeatherData.setWeatherIcon("02d");
        testWeatherData.setWindSpeed(5.5);
        testWeatherData.setWindDegree(250);
        testWeatherData.setCloudPercentage(65);
        testWeatherData.setVisibility(10000.0);
        testWeatherData.setMeasurementTime(LocalDateTime.now());
        testWeatherData.setRecordedAt(LocalDateTime.now());
    }
    
    @Test
    @DisplayName("GET /api/v1/weather/health - Should return 200 OK")
    void testHealth_Success() throws Exception {
        mockMvc.perform(get("/api/v1/weather/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Weather API is running"))
                .andExpect(jsonPath("$.data").value("OK"));
    }
    
    @Test
    @DisplayName("GET /api/v1/weather/current - Should return current weather")
    void testGetCurrentWeather_Success() throws Exception {
        // Arrange
        when(weatherService.getOrCreateLocation(anyString(), anyString(), anyDouble(), anyDouble()))
                .thenReturn(testLocation);
        when(weatherService.fetchAndSaveCurrentWeather(any(Location.class)))
                .thenReturn(testWeatherData);
        
        // Act & Assert
        mockMvc.perform(get("/api/v1/weather/current")
                .param("city", "London")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.city").value("London"))
                .andExpect(jsonPath("$.data.temperature").value(15.5));
    }
    
    @Test
    @DisplayName("GET /api/v1/weather/current - Should handle invalid city")
    void testGetCurrentWeather_InvalidCity() throws Exception {
        // Arrange
        when(weatherService.getOrCreateLocation(anyString(), anyString(), anyDouble(), anyDouble()))
                .thenReturn(testLocation);
        when(weatherService.fetchAndSaveCurrentWeather(any(Location.class)))
                .thenThrow(new InvalidCityException("City not found for the given coordinates"));
        
        // Act & Assert
        mockMvc.perform(get("/api/v1/weather/current")
                .param("city", "InvalidCity123")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("City not found"));
    }
    
    @Test
    @DisplayName("GET /api/v1/weather/current - Should handle API failure")
    void testGetCurrentWeather_ApiFailure() throws Exception {
        // Arrange
        when(weatherService.getOrCreateLocation(anyString(), anyString(), anyDouble(), anyDouble()))
                .thenReturn(testLocation);
        when(weatherService.fetchAndSaveCurrentWeather(any(Location.class)))
                .thenThrow(new WeatherApiException("Weather API unavailable"));
        
        // Act & Assert
        mockMvc.perform(get("/api/v1/weather/current")
                .param("city", "London")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Weather API unavailable"));
    }
    
    @Test
    @DisplayName("GET /api/v1/weather/current - Should handle empty city parameter")
    void testGetCurrentWeather_EmptyCity() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/v1/weather/current")
                .param("city", "")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error").value("City parameter is required and cannot be empty"));
    }
    
    @Test
    @DisplayName("GET /api/v1/weather/forecast - Should return forecast")
    void testGetForecast_Success() throws Exception {
        // Arrange
        when(weatherService.getOrCreateLocation(anyString(), anyString(), anyDouble(), anyDouble()))
                .thenReturn(testLocation);
        when(weatherService.fetchAndSaveForecast(any(Location.class)))
                .thenReturn(Arrays.asList());
        
        // Act & Assert
        mockMvc.perform(get("/api/v1/weather/forecast")
                .param("city", "London")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
    
    @Test
    @DisplayName("GET /api/v1/weather/historical - Should return historical data")
    void testGetHistoricalData_Success() throws Exception {
        // Arrange
        when(weatherService.getHistoricalData(anyLong(), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(Arrays.asList(testWeatherData));
        when(weatherService.getLocation(1L))
                .thenReturn(Optional.of(testLocation));
        
        // Act & Assert
        mockMvc.perform(get("/api/v1/weather/historical")
                .param("locationId", "1")
                .param("from", "2026-03-23")
                .param("to", "2026-03-30")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].city").value("London"));
    }
    
    @Test
    @DisplayName("GET /api/v1/weather/locations - Should return all locations")
    void testGetAllLocations_Success() throws Exception {
        // Arrange
        when(weatherService.getAllLocations())
                .thenReturn(Arrays.asList(testLocation));
        
        // Act & Assert
        mockMvc.perform(get("/api/v1/weather/locations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].city").value("London"));
    }
    
    @Test
    @DisplayName("POST /api/v1/weather/locations - Should create location")
    void testAddLocation_Success() throws Exception {
        // Arrange
        when(weatherService.getOrCreateLocation(anyString(), anyString(), anyDouble(), anyDouble()))
                .thenReturn(testLocation);
        
        // Act & Assert
        mockMvc.perform(post("/api/v1/weather/locations")
                .param("city", "London")
                .param("country", "GB")
                .param("latitude", "51.5074")
                .param("longitude", "-0.1278")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true));
    }
    
    @Test
    @DisplayName("DELETE /api/v1/weather/locations/{id} - Should delete location")
    void testDeleteLocation_Success() throws Exception {
        // Arrange
        doNothing().when(weatherService).deleteLocation(1L);
        
        // Act & Assert
        mockMvc.perform(delete("/api/v1/weather/locations/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
    
    @Test
    @DisplayName("GET /api/v1/weather/countries - Should return all countries")
    void testGetAllCountries_Success() throws Exception {
        // Arrange
        when(weatherService.getAllCountries())
                .thenReturn(Arrays.asList("GB", "FR", "JP", "US"));
        
        // Act & Assert
        mockMvc.perform(get("/api/v1/weather/countries"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.length()").value(4))
                .andExpect(jsonPath("$.data[0]").value("GB"));
    }
    
    @Test
    @DisplayName("GET /api/v1/weather/countries/{country}/cities - Should return cities for country")
    void testGetCitiesByCountry_Success() throws Exception {
        // Arrange
        when(weatherService.getCitiesByCountry("GB"))
                .thenReturn(Arrays.asList(testLocation));
        
        // Act & Assert
        mockMvc.perform(get("/api/v1/weather/countries/GB/cities"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].city").value("London"))
                .andExpect(jsonPath("$.data[0].country").value("GB"));
    }
    
    @Test
    @DisplayName("GET /api/v1/weather/countries/{country}/cities - Should return 404 for invalid country")
    void testGetCitiesByCountry_NotFound() throws Exception {
        // Arrange
        when(weatherService.getCitiesByCountry("XX"))
                .thenReturn(Arrays.asList());
        
        // Act & Assert
        mockMvc.perform(get("/api/v1/weather/countries/XX/cities"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }
        @Test
    @DisplayName("GET /api/v1/weather/countries/{country}/cities - Should return cities for Spain")
    void testGetCitiesByCountry_Spain_Success() throws Exception {
        // Arrange
        Location seville = new Location();
        seville.setId(3L);
        seville.setCity("Seville");
        seville.setCountry("ES");
        seville.setLatitude(37.3886);
        seville.setLongitude(-5.9823);
        seville.setCreatedAt(LocalDateTime.now());
        seville.setUpdatedAt(LocalDateTime.now());
        
        when(weatherService.getCitiesByCountry("ES"))
                .thenReturn(Arrays.asList(seville));
        
        // Act & Assert
        mockMvc.perform(get("/api/v1/weather/countries/ES/cities"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Cities retrieved successfully for country: ES"))
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].city").value("Seville"))
                .andExpect(jsonPath("$.data[0].country").value("ES"));
    }
}

