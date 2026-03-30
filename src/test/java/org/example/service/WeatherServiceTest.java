package org.example.service;

import org.example.dto.*;
import org.example.entity.Forecast;
import org.example.entity.Location;
import org.example.entity.WeatherData;
import org.example.repository.ForecastRepository;
import org.example.repository.LocationRepository;
import org.example.repository.WeatherDataRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("WeatherService Tests")
class WeatherServiceTest {
    
    @Mock
    private LocationRepository locationRepository;
    
    @Mock
    private WeatherDataRepository weatherDataRepository;
    
    @Mock
    private ForecastRepository forecastRepository;
    
    @Mock
    private OpenWeatherMapClient openWeatherMapClient;
    
    @InjectMocks
    private WeatherService weatherService;
    
    private Location testLocation;
    private WeatherData testWeatherData;
    private Forecast testForecast;
    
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
        
        testForecast = new Forecast();
        testForecast.setId(1L);
        testForecast.setLocation(testLocation);
        testForecast.setForecastDate(LocalDate.now());
        testForecast.setTemperature(15.5);
        testForecast.setTemperatureMin(10.0);
        testForecast.setTemperatureMax(20.0);
        testForecast.setFeelsLike(14.2);
        testForecast.setHumidity(72.0);
        testForecast.setPressure(1013.25);
        testForecast.setWeatherCondition("Clouds");
        testForecast.setWeatherDescription("Partly cloudy");
        testForecast.setWeatherIcon("02d");
        testForecast.setWindSpeed(5.5);
        testForecast.setCloudPercentage(65);
        testForecast.setPrecipitationProbability(0.2);
        testForecast.setRecordedAt(LocalDateTime.now());
    }
    
    @Test
    @DisplayName("Should get or create location successfully")
    void testGetOrCreateLocation_Success() {
        // Arrange
        when(locationRepository.existsByLatitudeAndLongitude(anyDouble(), anyDouble())).thenReturn(true);
        when(locationRepository.findByCity("London")).thenReturn(Optional.of(testLocation));
        
        // Act
        Location result = weatherService.getOrCreateLocation("London", "GB", 51.5074, -0.1278);
        
        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getCity()).isEqualTo("London");
        assertThat(result.getCountry()).isEqualTo("GB");
        verify(locationRepository).findByCity("London");
    }
    
    @Test
    @DisplayName("Should create new location when not exists")
    void testGetOrCreateLocation_CreateNew() {
        // Arrange
        when(locationRepository.existsByLatitudeAndLongitude(anyDouble(), anyDouble())).thenReturn(false);
        when(locationRepository.findByCity("Paris")).thenReturn(Optional.empty());
        when(locationRepository.save(any(Location.class))).thenReturn(testLocation);
        
        // Act
        Location result = weatherService.getOrCreateLocation("Paris", "FR", 48.8566, 2.3522);
        
        // Assert
        assertThat(result).isNotNull();
        verify(locationRepository).save(any(Location.class));
    }
    
    @Test
    @DisplayName("Should fetch and save current weather successfully")
    void testFetchAndSaveCurrentWeather_Success() {
        // Arrange
        CurrentWeatherResponse apiResponse = createMockCurrentWeatherResponse();
        when(openWeatherMapClient.getCurrentWeather(anyDouble(), anyDouble())).thenReturn(apiResponse);
        when(weatherDataRepository.save(any(WeatherData.class))).thenReturn(testWeatherData);
        
        // Act
        WeatherData result = weatherService.fetchAndSaveCurrentWeather(testLocation);
        
        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getTemperature()).isEqualTo(15.5);
        assertThat(result.getLocation().getCity()).isEqualTo("London");
        verify(openWeatherMapClient).getCurrentWeather(51.5074, -0.1278);
        verify(weatherDataRepository).save(any(WeatherData.class));
    }
    
    @Test
    @DisplayName("Should fetch and save forecast successfully")
    void testFetchAndSaveForecast_Success() {
        // Arrange
        ForecastResponse apiResponse = createMockForecastResponse();
        when(openWeatherMapClient.getForecast(anyDouble(), anyDouble())).thenReturn(apiResponse);
        when(forecastRepository.saveAll(anyList())).thenReturn(Arrays.asList(testForecast));
        
        // Act
        List<Forecast> result = weatherService.fetchAndSaveForecast(testLocation);
        
        // Assert
        assertThat(result).isNotEmpty();
        assertThat(result.get(0).getLocation().getCity()).isEqualTo("London");
        verify(openWeatherMapClient).getForecast(51.5074, -0.1278);
        verify(forecastRepository).saveAll(anyList());
    }
    
    @Test
    @DisplayName("Should get historical weather data")
    void testGetHistoricalData_Success() {
        // Arrange
        LocalDate startDate = LocalDate.now().minusDays(7);
        LocalDate endDate = LocalDate.now();
        when(weatherDataRepository.findByLocationAndDateRange(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(Arrays.asList(testWeatherData));
        
        // Act
        List<WeatherData> result = weatherService.getHistoricalData(1L, startDate, endDate);
        
        // Assert
        assertThat(result).isNotEmpty();
        assertThat(result.get(0).getTemperature()).isEqualTo(15.5);
        verify(weatherDataRepository).findByLocationAndDateRange(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class));
    }
    
    @Test
    @DisplayName("Should get latest weather for location")
    void testGetLatestWeather_Success() {
        // Arrange
        when(weatherDataRepository.findLatestByLocation(1L)).thenReturn(Optional.of(testWeatherData));
        
        // Act
        Optional<WeatherData> result = weatherService.getLatestWeather(1L);
        
        // Assert
        assertThat(result).isPresent();
        assertThat(result.get().getTemperature()).isEqualTo(15.5);
        verify(weatherDataRepository).findLatestByLocation(1L);
    }
    
    @Test
    @DisplayName("Should get upcoming forecast")
    void testGetUpcomingForecast_Success() {
        // Arrange
        when(forecastRepository.findUpcomingForecast(1L)).thenReturn(Arrays.asList(testForecast));
        
        // Act
        List<Forecast> result = weatherService.getUpcomingForecast(1L);
        
        // Assert
        assertThat(result).isNotEmpty();
        assertThat(result.get(0).getLocation().getCity()).isEqualTo("London");
        verify(forecastRepository).findUpcomingForecast(1L);
    }
    
    @Test
    @DisplayName("Should get all locations")
    void testGetAllLocations_Success() {
        // Arrange
        when(locationRepository.findAll()).thenReturn(Arrays.asList(testLocation));
        
        // Act
        List<Location> result = weatherService.getAllLocations();
        
        // Assert
        assertThat(result).isNotEmpty();
        assertThat(result.get(0).getCity()).isEqualTo("London");
        verify(locationRepository).findAll();
    }
    
    @Test
    @DisplayName("Should delete location successfully")
    void testDeleteLocation_Success() {
        // Arrange
        when(weatherDataRepository.findByLocationIdOrderByMeasurementTimeDesc(1L))
                .thenReturn(Arrays.asList(testWeatherData));
        when(forecastRepository.findUpcomingForecast(1L))
                .thenReturn(Arrays.asList(testForecast));
        
        // Act
        weatherService.deleteLocation(1L);
        
        // Assert
        verify(weatherDataRepository).deleteAll(anyList());
        verify(forecastRepository).deleteAll(anyList());
        verify(locationRepository).deleteById(1L);
    }
    
    // --- Helper methods ---
    
    private CurrentWeatherResponse createMockCurrentWeatherResponse() {
        CurrentWeatherResponse response = new CurrentWeatherResponse();
        response.setDt(System.currentTimeMillis() / 1000);
        
        MainWeatherData main = new MainWeatherData();
        main.setTemp(15.5);
        main.setFeelsLike(14.2);
        main.setHumidity(72.0);
        main.setPressure(1013.25);
        main.setTempMin(10.0);
        main.setTempMax(20.0);
        response.setMain(main);
        
        WeatherInfo weather = new WeatherInfo();
        weather.setMain("Clouds");
        weather.setDescription("Partly cloudy");
        weather.setIcon("02d");
        response.setWeather(Arrays.asList(weather));
        
        WindInfo wind = new WindInfo();
        wind.setSpeed(5.5);
        wind.setDegree(250);
        response.setWind(wind);
        
        CloudInfo clouds = new CloudInfo();
        clouds.setAll(65);
        response.setClouds(clouds);
        
        response.setVisibility(10000);
        response.setName("London");
        response.setCod(200);
        
        return response;
    }
    
    private ForecastResponse createMockForecastResponse() {
        ForecastResponse response = new ForecastResponse();
        response.setCod("200");
        
        ForecastItem item = new ForecastItem();
        item.setDt(System.currentTimeMillis() / 1000);
        
        MainWeatherData main = new MainWeatherData();
        main.setTemp(15.5);
        main.setFeelsLike(14.2);
        main.setHumidity(72.0);
        main.setPressure(1013.25);
        main.setTempMin(10.0);
        main.setTempMax(20.0);
        item.setMain(main);
        
        WeatherInfo weather = new WeatherInfo();
        weather.setMain("Clouds");
        weather.setDescription("Partly cloudy");
        weather.setIcon("02d");
        item.setWeather(Arrays.asList(weather));
        
        WindInfo wind = new WindInfo();
        wind.setSpeed(5.5);
        wind.setDegree(250);
        item.setWind(wind);
        
        CloudInfo clouds = new CloudInfo();
        clouds.setAll(65);
        item.setClouds(clouds);
        
        item.setPop(0.2);
        item.setVisibility(10000);
        
        response.setList(Arrays.asList(item));
        return response;
    }
    
    @Test
    @DisplayName("Should get cities by country")
    void testGetCitiesByCountry_Success() {
        // Arrange
        when(locationRepository.findByCountryOrderByCityAsc("GB"))
                .thenReturn(Arrays.asList(testLocation));
        
        // Act
        List<Location> result = weatherService.getCitiesByCountry("GB");
        
        // Assert
        assertThat(result).isNotEmpty();
        assertThat(result.get(0).getCountry()).isEqualTo("GB");
        assertThat(result.get(0).getCity()).isEqualTo("London");
        verify(locationRepository).findByCountryOrderByCityAsc("GB");
    }
    
    @Test
    @DisplayName("Should get all countries")
    void testGetAllCountries_Success() {
        // Arrange
        when(locationRepository.findAllDistinctCountries())
                .thenReturn(Arrays.asList("GB", "FR", "JP", "US"));
        
        // Act
        List<String> result = weatherService.getAllCountries();
        
        // Assert
        assertThat(result).isNotEmpty();
        assertThat(result).contains("GB", "FR", "JP", "US");
        assertThat(result.size()).isEqualTo(4);
        verify(locationRepository).findAllDistinctCountries();
    }
}

