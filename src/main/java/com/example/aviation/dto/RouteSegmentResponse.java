package com.example.aviation.dto;

import com.example.aviation.enums.TransportationType;

public record RouteSegmentResponse(
        Long transportationId,
        String origin,
        String destination,
        TransportationType transportationType
) {
}