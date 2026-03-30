# Weather API - Java Spring Boot Application

A comprehensive REST API for weather data management built with Spring Boot, providing current weather conditions, 5-day forecasts, and historical weather data storage with PostgreSQL.

## Features

✅ **Current Weather** - Real-time weather data for any city  
✅ **5-Day Forecast** - Detailed weather predictions  
✅ **Historical Data** - Store and retrieve past weather records  
✅ **Location Management** - Add, view, and manage monitored locations  
✅ **PostgreSQL Integration** - Persistent storage of weather data  
✅ **OpenWeatherMap API** - Integration with external weather data provider  
✅ **Swagger/OpenAPI** - Auto-generated API documentation  
✅ **Unit Tests** - Comprehensive test coverage  

## Project Structure

```
weather-api/
├── src/
│   ├── main/
│   │   ├── java/org/example/
│   │   │   ├── Main.java                          # Spring Boot entry point
│   │   │   ├── config/
│   │   │   │   └── AppConfiguration.java          # Application bean configuration
│   │   │   ├── controller/
│   │   │   │   └── WeatherController.java         # REST API endpoints
│   │   │   ├── service/
│   │   │   │   ├── WeatherService.java            # Business logic
│   │   │   │   └── OpenWeatherMapClient.java      # External API client
│   │   │   ├── entity/
│   │   │   │   ├── Location.java                  # Location JPA entity
│   │   │   │   ├── WeatherData.java               # Weather records JPA entity
│   │   │   │   └── Forecast.java                  # Forecast JPA entity
│   │   │   ├── repository/
│   │   │   │   ├── LocationRepository.java        # Location data access
│   │   │   │   ├── WeatherDataRepository.java     # Weather data access
│   │   │   │   └── ForecastRepository.java        # Forecast data access
│   │   │   └── dto/
│   │   │       ├── OpenWeatherDtos.java           # External API DTO models
│   │   │       └── ResponseDtos.java              # API response models
│   │   └── resources/
│   │       └── application.properties             # Configuration properties
│   └── test/
│       └── java/org/example/
│           ├── service/
│           │   └── WeatherServiceTest.java        # Service layer tests
│           └── controller/
│               └── WeatherControllerTest.java     # API endpoint tests
├── pom.xml                                        # Maven configuration
└── README.md                                      # This file
```

## Technology Stack

- **Framework**: Spring Boot 3.2.3
- **Java**: Java 25 (LTS)
- **Database**: PostgreSQL
- **ORM**: Spring Data JPA / Hibernate
- **Database Driver**: PostgreSQL JDBC Driver
- **API Documentation**: SpringDoc OpenAPI (Swagger UI)
- **Testing**: JUnit 5, Mockito, Spring Boot Test
- **Utilities**: Lombok, Jackson
- **Build Tool**: Maven

## Prerequisites

1. **Java 25+** - Download from [Oracle JDK](https://www.oracle.com/java/technologies/downloads/)
2. **Maven 3.8+** - Download from [Apache Maven](https://maven.apache.org/)
3. **PostgreSQL 12+** - Download from [PostgreSQL](https://www.postgresql.org/)
4. **OpenWeatherMap API Key** - Get free key from [OpenWeatherMap](https://openweathermap.org/api)

## Installation & Setup

### 1. Install/Verify Prerequisites

```bash
java -version           # Should show Java 25.x
mvn -version            # Should show Maven 3.8+
psql --version          # Should show PostgreSQL 12+
```

### 2. Create PostgreSQL Database

```bash
psql -U postgres

# Inside psql shell:
CREATE DATABASE weather_db;
CREATE USER weather_user WITH PASSWORD 'weather_password';
GRANT ALL PRIVILEGES ON DATABASE weather_db TO weather_user;
\q
```

### 3. Configure Application Properties

Edit `src/main/resources/application.properties`:

```properties
# Database
spring.datasource.url=jdbc:postgresql://localhost:5432/weather_db
spring.datasource.username=weather_user
spring.datasource.password=weather_password

# OpenWeatherMap API
weather.api.key=YOUR_OPENWEATHERMAP_API_KEY
```

Or set environment variable (recommended for production):

```bash
# Windows (PowerShell)
$env:OPENWEATHER_API_KEY = "YOUR_API_KEY"

# Linux/macOS
export OPENWEATHER_API_KEY=YOUR_API_KEY
```

### 4. Build the Project

```bash
cd c:\Users\PraveenMerugu\IdeaProjects\copilot_tasks
mvn clean install
```

### 5. Run the Application

**Option A: Using Maven**
```bash
mvn spring-boot:run
```

**Option B: Run JAR directly**
```bash
java -jar target/copilot_tasks-1.0-SNAPSHOT.jar
```

**Option C: Run from IDE**
- Right-click `Main.java` → Run 'Main.main()'

The application will start on `http://localhost:8080`

## API Endpoints

### Health Check
```bash
GET /api/v1/weather/health
```

### Current Weather
```bash
GET /api/v1/weather/current?city=London&country=GB
```

**Response:**
```json
{
  "success": true,
  "message": "Current weather retrieved successfully",
  "data": {
    "city": "London",
    "country": "GB",
    "temperature": 15.5,
    "feelsLike": 14.2,
    "humidity": 72.0,
    "pressure": 1013.25,
    "description": "Partly cloudy",
    "icon": "02d",
    "windSpeed": 5.5,
    "windDegree": 250,
    "cloudPercentage": 65,
    "measurementTime": "2026-03-30T14:30:00"
  }
}
```

### 5-Day Forecast
```bash
GET /api/v1/weather/forecast?city=London
```

**Response:**
```json
{
  "success": true,
  "message": "Forecast retrieved successfully",
  "data": [
    {
      "date": "2026-03-30",
      "temperature": 15.5,
      "temperatureMin": 10.0,
      "temperatureMax": 20.0,
      "condition": "Clouds",
      "description": "Partly cloudy",
      "windSpeed": 5.5,
      "precipitationProbability": 0.2
    }
  ]
}
```

### Historical Weather Data
```bash
GET /api/v1/weather/historical?locationId=1&from=2026-03-23&to=2026-03-30
```

### Get All Locations
```bash
GET /api/v1/weather/locations
```

### Add New Location
```bash
POST /api/v1/weather/locations?city=Paris&country=FR&latitude=48.8566&longitude=2.3522
```

### Delete Location
```bash
DELETE /api/v1/weather/locations/{id}
```

## API Documentation

Access Swagger UI for interactive API documentation:

```
http://localhost:8080/api/v1/swagger-ui.html
```

Or access OpenAPI JSON specification:

```
http://localhost:8080/api/v1/api-docs
```

## Running Tests

### Run All Tests
```bash
mvn test
```

### Run Specific Test Class
```bash
mvn test -Dtest=WeatherServiceTest
```

### Run Tests with Coverage
```bash
mvn test jacoco:report
```

## Build & Package

### Create Executable JAR
```bash
mvn clean package
```

JAR file will be created at: `target/copilot_tasks-1.0-SNAPSHOT.jar`

### Run Packaged Application
```bash
java -jar target/copilot_tasks-1.0-SNAPSHOT.jar
```

## Configuration

### Application Properties
Located in `src/main/resources/application.properties`

Key configurations:
- `spring.datasource.url` - PostgreSQL connection URL
- `weather.api.key` - OpenWeatherMap API key
- `weather.api.base-url` - OpenWeatherMap API endpoint
- `spring.jpa.hibernate.ddl-auto` - Auto schema creation (update/create/validate)
- `logging.level.org.example` - Application logging level

### Database Initialization

Tables are automatically created on first run via Hibernate:
- `locations` - Geographic locations
- `weather_data` - Historical weather records
- `forecasts` - 5-day forecasts

## Troubleshooting

### Issue: PostgreSQL Connection Failed
**Solution:** Verify PostgreSQL is running and credentials are correct in `application.properties`

### Issue: OpenWeatherMap API Timeout
**Solution:** Check internet connection and API key validity. Verify API rate limit not exceeded.

### Issue: Port 8080 Already in Use
**Solution:** Change port in `application.properties`:
```properties
server.port=8081
```

### Issue: Tests Failing
**Solution:** 
1. Ensure database is running: `psql -U weather_user -d weather_db`
2. Clear test database: `mvn test -DskipTests`
3. Check Maven version: `mvn -version` (requires 3.8+)

## Development Notes

### Adding New Endpoints
1. Create method in `WeatherController`
2. Add service logic in `WeatherService`
3. Create DTOs in `ResponseDtos.java` if needed
4. Write tests in `WeatherControllerTest.java`

### Database Migrations
For production, consider using Flyway or Liquibase instead of `hibernate.ddl-auto=update`:

Add to `pom.xml`:
```xml
<dependency>
    <groupId>org.flywaydb</groupId>
    <artifactId>flyway-core</artifactId>
</dependency>
```

### Caching Weather Data
Enable Spring caching:

1. Add `@EnableCaching` to `Main.java`
2. Add `spring-boot-starter-cache` dependency
3. Annotate cacheablMethods with `@Cacheable`

### API Security
Consider adding:
1. Spring Security for authentication
2. API key validation
3. Rate limiting (via Spring Cloud Sleuth or custom interceptor)
4. CORS configuration

## Performance Optimization

- Database indexes on `location_id` and `measurement_time` for faster queries
- Batch inserts configured in Hibernate (batch_size=20)
- Connection pooling via HikariCP (default Spring Boot)
- Async processing for forecast updates (future enhancement)

## License

This project is provided as-is for educational and development purposes.

## Support

For issues or questions:
1. Check API documentation at `/api/v1/swagger-ui.html`
2. Review test files for usage examples
3. Check `application.properties` for configuration

## Next Steps

1. ✅ Set up PostgreSQL database
2. ✅ Install Maven
3. ✅ Configure OpenWeatherMap API key
4. ✅ Build and run application
5. ✅ Test endpoints using Swagger UI or cURL
6. 🔲 Deploy to production environment
7. 🔲 Set up CI/CD pipeline (GitHub Actions, Jenkins, etc.)
8. 🔲 Add monitoring and logging (ELK Stack, CloudWatch)
9. 🔲 Implement caching layer (Redis)
10. 🔲 Add user authentication and authorization
