package com.example.week14FunctionCalling.domain;

/**
 * Response record for weather information
 */
public record WeatherResponse(
        String city,
        double temperature,
        String description,
        int humidity) {
}
