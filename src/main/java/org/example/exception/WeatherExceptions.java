package org.example.exception;

/**
 * Custom exception for weather API related errors
 */
public class WeatherApiException extends RuntimeException {
    public WeatherApiException(String message) {
        super(message);
    }

    public WeatherApiException(String message, Throwable cause) {
        super(message, cause);
    }
}

/**
 * Custom exception for invalid city errors
 */
public class InvalidCityException extends RuntimeException {
    public InvalidCityException(String message) {
        super(message);
    }

    public InvalidCityException(String message, Throwable cause) {
        super(message, cause);
    }
}