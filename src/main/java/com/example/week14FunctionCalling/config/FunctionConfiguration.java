package com.example.week14FunctionCalling.config;

import com.example.week14FunctionCalling.domain.*;
import com.example.week14FunctionCalling.service.ExternalApiService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;

import java.util.function.Function;

/**
 * Configuration class for registering function calling tools
 */
@Configuration
public class FunctionConfiguration {

    private final ExternalApiService externalApiService;

    public FunctionConfiguration(ExternalApiService externalApiService) {
        this.externalApiService = externalApiService;
    }

    /**
     * Weather tool function
     * Registered as a bean for LLM function calling
     */
    @Bean
    @Description("Get current weather information for a city. Use this when the user asks about weather, temperature, climate conditions, or if they need an umbrella. The function requires a city name and returns temperature in Celsius, weather description, and humidity percentage.")
    public Function<WeatherRequest, WeatherResponse> weatherFunction() {
        return externalApiService::getWeather;
    }

    /**
     * Flight tool function
     * Registered as a bean for LLM function calling
     */
    @Bean
    @Description("Get flight status and destination information. Use this when the user asks about flights, flight status, landing location, arrival destination, or travel plans. The function requires a flight number (like AI123) and returns the flight status, departure airport, arrival airport, and destination city.")
    public Function<FlightRequest, FlightResponse> flightFunction() {
        return externalApiService::getFlightInfo;
    }
}
