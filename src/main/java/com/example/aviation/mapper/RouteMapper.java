package com.example.aviation.mapper;

import com.example.aviation.dto.RouteResponse;
import com.example.aviation.dto.RouteSegmentResponse;
import com.example.aviation.entity.Transportation;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
public class RouteMapper {

    public RouteResponse toRouteResponse(Transportation... transportations) {
        List<RouteSegmentResponse> segments = Arrays.stream(transportations)
                .map(this::toSegmentResponse)
                .toList();

        return new RouteResponse(segments);
    }

    private RouteSegmentResponse toSegmentResponse(Transportation transportation) {
        return new RouteSegmentResponse(
                transportation.getId(),
                transportation.getOriginLocation().getLocationCode(),
                transportation.getDestinationLocation().getLocationCode(),
                transportation.getTransportationType()
        );
    }
}