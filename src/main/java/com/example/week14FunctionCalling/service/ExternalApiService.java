package com.example.week14FunctionCalling.service;

import com.example.week14FunctionCalling.domain.*;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Service for calling external APIs (Weather and Flight)
 */
@Service
public class ExternalApiService {

    private final WebClient webClient;

    @Value("${weather.api.key}")
    private String weatherApiKey;

    @Value("${weather.api.url}")
    private String weatherApiUrl;

    @Value("${flight.api.key}")
    private String flightApiKey;

    @Value("${flight.api.url}")
    private String flightApiUrl;

    public ExternalApiService(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.build();
    }

    /**
     * Get weather information for a city
     * 
     * @param request Weather request with city name
     * @return Weather response with temperature and conditions
     */
    public WeatherResponse getWeather(WeatherRequest request) {
        try {
            JsonNode response = webClient.get()
                    .uri(weatherApiUrl + "?q={city}&appid={apiKey}&units=metric",
                            request.city(), weatherApiKey)
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .block();

            if (response == null) {
                return new WeatherResponse(request.city(), 0.0, "Unknown", 0);
            }

            double temperature = response.path("main").path("temp").asDouble();
            String description = response.path("weather").get(0).path("description").asText();
            int humidity = response.path("main").path("humidity").asInt();

            return new WeatherResponse(
                    request.city(),
                    temperature,
                    description,
                    humidity);
        } catch (Exception e) {
            // Return mock data if API fails
            return new WeatherResponse(
                    request.city(),
                    22.0,
                    "partly cloudy",
                    65);
        }
    }

    /**
     * Get flight information
     * 
     * @param request Flight request with flight number
     * @return Flight response with status and destination
     */
    public FlightResponse getFlightInfo(FlightRequest request) {
        try {
            JsonNode response = webClient.get()
                    .uri(flightApiUrl + "?access_key={apiKey}&flight_iata={flightNumber}",
                            flightApiKey, request.flightNumber())
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .block();

            if (response == null || !response.has("data") || response.path("data").isEmpty()) {
                return getMockFlightData(request.flightNumber());
            }

            JsonNode flightData = response.path("data").get(0);
            String status = flightData.path("flight_status").asText();
            String departure = flightData.path("departure").path("airport").asText();
            String arrival = flightData.path("arrival").path("airport").asText();
            String destination = flightData.path("arrival").path("iata").asText();

            return new FlightResponse(
                    request.flightNumber(),
                    status,
                    departure,
                    arrival,
                    destination);
        } catch (Exception e) {
            // Return mock data if API fails
            return getMockFlightData(request.flightNumber());
        }
    }

    /**
     * Mock flight data for testing when API is unavailable
     */
    private FlightResponse getMockFlightData(String flightNumber) {
        return new FlightResponse(
                flightNumber,
                "scheduled",
                "JFK",
                "LHR",
                "London");
    }
}
