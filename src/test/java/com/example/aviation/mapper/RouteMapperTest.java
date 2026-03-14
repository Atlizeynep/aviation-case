package com.example.aviation.mapper;

import com.example.aviation.dto.RouteResponse;
import com.example.aviation.dto.RouteSegmentResponse;
import com.example.aviation.entity.Location;
import com.example.aviation.entity.Transportation;
import com.example.aviation.enums.TransportationType;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class RouteMapperTest {

    private final RouteMapper routeMapper = new RouteMapper();



    @Test
    void mapMultipleTransportationsToRouteResponse() {
        Transportation first = createTransportation(
                1L,
                11L, "CCIST",
                12L, "IST",
                TransportationType.BUS
        );

        Transportation second = createTransportation(
                2L,
                12L, "IST",
                13L, "LHR",
                TransportationType.FLIGHT
        );

        RouteResponse result = routeMapper.toRouteResponse(first, second);

        assertEquals(2, result.segments().size());

        assertEquals("CCIST", result.segments().get(0).origin());
        assertEquals("IST", result.segments().get(0).destination());
        assertEquals(TransportationType.BUS, result.segments().get(0).transportationType());

        assertEquals("IST", result.segments().get(1).origin());
        assertEquals("LHR", result.segments().get(1).destination());
        assertEquals(TransportationType.FLIGHT, result.segments().get(1).transportationType());
    }

    private Transportation createTransportation(Long transportationId,
                                                Long originId,
                                                String originCode,
                                                Long destinationId,
                                                String destinationCode,
                                                TransportationType type) {

        Location origin = Location.builder()
                .id(originId)
                .locationCode(originCode)
                .name("Origin")
                .country("TR")
                .city("Istanbul")
                .build();

        Location destination = Location.builder()
                .id(destinationId)
                .locationCode(destinationCode)
                .name("Destination")
                .country("UK")
                .city("London")
                .build();

        return Transportation.builder()
                .id(transportationId)
                .originLocation(origin)
                .destinationLocation(destination)
                .transportationType(type)
                .operatingDays(Set.of(1, 2, 3, 4, 5, 6, 7))
                .build();
    }
}