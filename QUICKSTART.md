# Weather API - Quick Start Guide

## ⚡ 5-Minute Setup

### Step 1: Install Dependencies (Windows)

**Java 25:**
```powershell
# Download from: https://www.oracle.com/java/technologies/downloads/
# Or use Chocolatey:
choco install openjdk25
```

**Maven:**
```powershell
# Using Chocolatey (if you have it)
choco install maven

# Or download from: https://maven.apache.org/download.cgi
# Extract and add to PATH
```

**PostgreSQL:**
```powershell
# Using Chocolatey
choco install postgresql

# Or download from: https://www.postgresql.org/download/windows/
```

### Step 2: Create Database

Open PostgreSQL Command Line:
```sql
-- Create database
CREATE DATABASE weather_db;

-- Create user
CREATE USER weather_user WITH PASSWORD 'weather_password';

-- Grant privileges
GRANT ALL PRIVILEGES ON DATABASE weather_db TO weather_user;

-- Verify
\l
\q
```

### Step 3: Configure Application

Navigate to project root:
```bash
cd c:\Users\PraveenMerugu\IdeaProjects\copilot_tasks
```

**Option A: Using application.properties**
- Open `src/main/resources/application.properties`
- Update if needed (defaults should work if PostgreSQL is set up as above)
- Replace `YOUR_OPENWEATHERMAP_API_KEY` with your actual API key

**Get OpenWeatherMap API Key:**
1. Visit: https://openweathermap.org/api
2. Sign up for free account
3. Go to API section and copy your API key
4. Update in `application.properties`:
   ```properties
   weather.api.key=YOUR_ACTUAL_API_KEY_HERE
   ```

**Option B: Using Environment Variable (Recommended)**
```powershell
# Set environment variable
$env:OPENWEATHER_API_KEY = "YOUR_ACTUAL_API_KEY_HERE"

# Verify it's set
$env:OPENWEATHER_API_KEY
```

### Step 4: Build Project

```bash
cd c:\Users\PraveenMerugu\IdeaProjects\copilot_tasks
mvn clean install
```

First build may take 2-3 minutes while Maven downloads dependencies.

### Step 5: Run Application

```bash
mvn spring-boot:run
```

Or run JAR after building:
```bash
java -jar target/copilot_tasks-1.0-SNAPSHOT.jar
```

You should see:
```
2026-03-30 14:35:00 INFO o.s.b.w.e.tomcat.TomcatWebServer - Tomcat started on port(s): 8080 (http) with context path ''
```

### Step 6: Test API

**Health Check:**
```bash
curl http://localhost:8080/api/v1/weather/health
```

**Get Current Weather:**
```bash
curl "http://localhost:8080/api/v1/weather/current?city=London"
```

**View Swagger UI:**
Open in browser: `http://localhost:8080/api/v1/swagger-ui.html`

---

## 🧪 Running Tests

```bash
# Run all tests
mvn test

# Run specific test
mvn test -Dtest=WeatherServiceTest

# Run with coverage
mvn test jacoco:report
```

Expected output: All tests should PASS ✅

---

## 📋 API Quick Reference

All endpoints require PostgreSQL running and OpenWeatherMap API key set.

### 1. Health Check
```bash
curl http://localhost:8080/api/v1/weather/health
```

### 2. Get Current Weather
```bash
curl "http://localhost:8080/api/v1/weather/current?city=London"
```

### 3. Get 5-Day Forecast
```bash
curl "http://localhost:8080/api/v1/weather/forecast?city=Paris"
```

### 4. Get All Locations
```bash
curl http://localhost:8080/api/v1/weather/locations
```

### 5. Add Location
```bash
curl -X POST "http://localhost:8080/api/v1/weather/locations?city=Tokyo&country=JP&latitude=35.6762&longitude=139.6503"
```

### 6. Get Historical Data
```bash
curl "http://localhost:8080/api/v1/weather/historical?locationId=1&from=2026-03-23&to=2026-03-30"
```

### 7. Delete Location
```bash
curl -X DELETE "http://localhost:8080/api/v1/weather/locations/1"
```

---

## ⚙️ Common Configuration Changes

### Change Server Port
Edit `src/main/resources/application.properties`:
```properties
server.port=8081
```

### Enable SQL Logging
Edit `src/main/resources/application.properties`:
```properties
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

### Change Database Connection
Edit `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://your-host:5432/your_db
spring.datasource.username=your_user
spring.datasource.password=your_password
```

---

## 🐛 Troubleshooting

| Issue | Solution |
|-------|----------|
| `mvn command not found` | Install Maven or add to PATH |
| `java command not found` | Install Java 25+ or add JAVA_HOME to PATH |
| `Connection refused to database` | Start PostgreSQL: `pg_ctl -D "C:\Program Files\PostgreSQL\data" start` |
| `API timeout` | Check internet connection, API key, or rate limits |
| `Port 8080 in use` | Change port in `application.properties` to 8081 |
| `Tests failing` | Ensure PostgreSQL is running and accessible |

---

## 📚 Project Files Summary

| File | Purpose |
|------|---------|
| `Main.java` | Spring Boot application entry point |
| `WeatherController.java` | REST API endpoints |
| `WeatherService.java` | Business logic |
| `OpenWeatherMapClient.java` | External API integration |
| `Location.java` | Database entity for cities |
| `WeatherData.java` | Database entity for historical data |
| `Forecast.java` | Database entity for forecasts |
| `application.properties` | Configuration |
| `pom.xml` | Maven dependencies |

---

## 🚀 Next Steps After Setup

1. **Test with different cities:**
   ```bash
   curl "http://localhost:8080/api/v1/weather/current?city=New%20York"
   curl "http://localhost:8080/api/v1/weather/current?city=Tokyo"
   ```

2. **Store data:**
   - Each API call stores data in PostgreSQL
   - Query historical data with `/historical` endpoint

3. **View API docs:**
   - Navigate to `http://localhost:8080/api/v1/swagger-ui.html`
   - Try requests directly from Swagger UI

4. **Explore database:**
   ```bash
   psql -U weather_user -d weather_db
   SELECT * FROM locations;
   SELECT * FROM weather_data;
   SELECT * FROM forecasts;
   ```

5. **Deploy:**
   - Build JAR: `mvn clean package`
   - Deploy JAR to server: `java -jar copilot_tasks-1.0-SNAPSHOT.jar`

---

## 📞 Support Resources

- **Spring Boot Docs**: https://spring.io/projects/spring-boot
- **OpenWeatherMap API**: https://openweathermap.org/api
- **PostgreSQL Docs**: https://www.postgresql.org/docs/
- **Maven Guide**: https://maven.apache.org/guides/

---

## Maven Wrapper (Alternative Setup)

If Maven is not installed globally, use the included Maven wrapper (if available):

**Windows:**
```bash
.\mvnw.cmd clean install
.\mvnw.cmd spring-boot:run
```

**Linux/macOS:**
```bash
./mvnw clean install
./mvnw spring-boot:run
```

---

**Created:** March 30, 2026  
**Project:** Weather API - Spring Boot REST Service  
**Status:** ✅ Ready for Development
