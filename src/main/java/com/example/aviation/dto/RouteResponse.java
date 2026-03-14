package com.example.aviation.dto;

import java.util.List;

public record RouteResponse(List<RouteSegmentResponse> segments) {
}