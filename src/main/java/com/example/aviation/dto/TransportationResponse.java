package com.example.aviation.dto;

import com.example.aviation.enums.TransportationType;

import java.util.Set;

public record TransportationResponse(
        Long id,
        Long originLocationId,
        String originLocationCode,
        Long destinationLocationId,
        String destinationLocationCode,
        TransportationType transportationType,
        Set<Integer> operatingDays
) {
}