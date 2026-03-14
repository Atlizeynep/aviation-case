package com.example.aviation.service;

import com.example.aviation.dto.RouteResponse;
import com.example.aviation.dto.RouteSearchData;
import com.example.aviation.dto.RouteSegmentResponse;
import com.example.aviation.entity.Location;
import com.example.aviation.entity.Transportation;
import com.example.aviation.enums.TransportationType;
import com.example.aviation.mapper.RouteMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RouteBuilderTest {

    @Mock
    private RouteMapper routeMapper;

    @InjectMocks
    private RouteBuilder routeBuilder;

    @Test
    void buildDirectRoute() {
        Long originId = 1L;
        Long destinationId = 2L;

        Transportation flight = createTransportation(
                10L, originId, "IST",
                destinationId, "LHR",
                TransportationType.FLIGHT
        );

        RouteResponse directRoute = createRoute(
                createSegment(10L, "IST", "LHR", TransportationType.FLIGHT)
        );

        when(routeMapper.toRouteResponse(flight)).thenReturn(directRoute);

        RouteSearchData data = new RouteSearchData(
                List.of(flight),
                List.of(),
                List.of()
        );

        List<RouteResponse> result = routeBuilder.build(originId, destinationId, data);

        assertEquals(1, result.size());
        assertEquals(1, result.get(0).segments().size());
        assertEquals("IST", result.get(0).segments().get(0).origin());
        assertEquals("LHR", result.get(0).segments().get(0).destination());
    }

    @Test
    void buildBeforeFlightRoute() {
        Long originId = 1L;
        Long flightOriginId = 2L;
        Long destinationId = 3L;

        Transportation beforeTransfer = createTransportation(
                100L, originId, "CCIST",
                flightOriginId, "IST",
                TransportationType.BUS
        );

        Transportation flight = createTransportation(
                200L, flightOriginId, "IST",
                destinationId, "LHR",
                TransportationType.FLIGHT
        );

        RouteResponse route = createRoute(
                createSegment(100L, "CCIST", "IST", TransportationType.BUS),
                createSegment(200L, "IST", "LHR", TransportationType.FLIGHT)
        );

        when(routeMapper.toRouteResponse(beforeTransfer, flight)).thenReturn(route);

        RouteSearchData data = new RouteSearchData(
                List.of(flight),
                List.of(beforeTransfer),
                List.of()
        );

        List<RouteResponse> result = routeBuilder.build(originId, destinationId, data);

        assertEquals(1, result.size());
        assertEquals(2, result.get(0).segments().size());
    }

    @Test
    void buildAfterFlightRoute() {
        Long originId = 1L;
        Long flightDestinationId = 2L;
        Long destinationId = 3L;

        Transportation flight = createTransportation(
                200L, originId, "IST",
                flightDestinationId, "LHR",
                TransportationType.FLIGHT
        );

        Transportation afterTransfer = createTransportation(
                300L, flightDestinationId, "LHR",
                destinationId, "WEMB",
                TransportationType.UBER
        );

        RouteResponse route = createRoute(
                createSegment(200L, "IST", "LHR", TransportationType.FLIGHT),
                createSegment(300L, "LHR", "WEMB", TransportationType.UBER)
        );

        when(routeMapper.toRouteResponse(flight, afterTransfer)).thenReturn(route);

        RouteSearchData data = new RouteSearchData(
                List.of(flight),
                List.of(),
                List.of(afterTransfer)
        );

        List<RouteResponse> result = routeBuilder.build(originId, destinationId, data);

        assertEquals(1, result.size());
        assertEquals(2, result.get(0).segments().size());
    }

    @Test
    void buildFullRoute() {
        Long originId = 1L;
        Long flightOriginId = 2L;
        Long flightDestinationId = 3L;
        Long destinationId = 4L;

        Transportation beforeTransfer = createTransportation(
                101L, originId, "CCIST",
                flightOriginId, "IST",
                TransportationType.BUS
        );

        Transportation flight = createTransportation(
                201L, flightOriginId, "IST",
                flightDestinationId, "LHR",
                TransportationType.FLIGHT
        );

        Transportation afterTransfer = createTransportation(
                301L, flightDestinationId, "LHR",
                destinationId, "WEMB",
                TransportationType.UBER
        );

        RouteResponse fullRoute = createRoute(
                createSegment(101L, "CCIST", "IST", TransportationType.BUS),
                createSegment(201L, "IST", "LHR", TransportationType.FLIGHT),
                createSegment(301L, "LHR", "WEMB", TransportationType.UBER)
        );

        when(routeMapper.toRouteResponse(beforeTransfer, flight, afterTransfer)).thenReturn(fullRoute);

        RouteSearchData data = new RouteSearchData(
                List.of(flight),
                List.of(beforeTransfer),
                List.of(afterTransfer)
        );

        List<RouteResponse> result = routeBuilder.build(originId, destinationId, data);

        assertEquals(1, result.size());
        assertEquals(3, result.get(0).segments().size());
    }

    @Test
    void snotAddDuplicateRoutes() {
        Long originId = 1L;
        Long destinationId = 2L;

        Transportation flight1 = createTransportation(
                10L, originId, "IST",
                destinationId, "LHR",
                TransportationType.FLIGHT
        );

        Transportation flight2 = createTransportation(
                10L, originId, "IST",
                destinationId, "LHR",
                TransportationType.FLIGHT
        );

        RouteResponse directRoute = createRoute(
                createSegment(10L, "IST", "LHR", TransportationType.FLIGHT)
        );

        when(routeMapper.toRouteResponse(flight1)).thenReturn(directRoute);
        when(routeMapper.toRouteResponse(flight2)).thenReturn(directRoute);

        RouteSearchData data = new RouteSearchData(
                List.of(flight1, flight2),
                List.of(),
                List.of()
        );

        List<RouteResponse> result = routeBuilder.build(originId, destinationId, data);

        assertEquals(1, result.size());
    }

    @Test
    void returnEmptyListWhenNoRouteExists() {
        RouteSearchData data = new RouteSearchData(
                List.of(),
                List.of(),
                List.of()
        );

        List<RouteResponse> result = routeBuilder.build(1L, 2L, data);

        assertEquals(0, result.size());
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

    private RouteSegmentResponse createSegment(Long id,
                                               String origin,
                                               String destination,
                                               TransportationType type) {
        return new RouteSegmentResponse(id, origin, destination, type);
    }

    private RouteResponse createRoute(RouteSegmentResponse... segments) {
        return new RouteResponse(List.of(segments));
    }
}