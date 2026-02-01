package com.example.week14FunctionCalling.domain;

/**
 * Response record for flight information
 */
public record FlightResponse(
        String flightNumber,
        String status,
        String departure,
        String arrival,
        String destination) {
}
