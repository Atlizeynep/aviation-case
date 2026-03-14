package com.example.aviation.service;

import com.example.aviation.dto.RouteResponse;
import com.example.aviation.dto.RouteSearchData;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RouteService {

    private final RouteDataLoader routeDataLoader;
    private final RouteBuilder routeBuilder;

    public List<RouteResponse> findRoutes(Long originId, Long destinationId, LocalDate date) {
        int day = date.getDayOfWeek().getValue();

        RouteSearchData data = routeDataLoader.load(day, originId, destinationId);

        return routeBuilder.build(
                originId,
                destinationId,
                data
        );
    }
}