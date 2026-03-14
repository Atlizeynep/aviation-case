package com.example.aviation.service;

import com.example.aviation.dto.RouteSearchData;
import com.example.aviation.entity.Location;
import com.example.aviation.entity.Transportation;
import com.example.aviation.enums.TransportationType;
import com.example.aviation.repository.TransportationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RouteDataLoaderTest {

    @Mock
    private TransportationRepository transportationRepository;

    @InjectMocks
    private RouteDataLoader routeDataLoader;

    @Test
    void loadRouteData() {
        int day = 5;
        Long originId = 1L;
        Long destinationId = 5L;

        Transportation before1 = createTransportation(
                1L, 1L, "CCIST",
                2L, "IST",
                TransportationType.BUS
        );

        Transportation before2 = createTransportation(
                2L, 1L, "CCIST",
                3L, "SAW",
                TransportationType.UBER
        );

        Transportation after1 = createTransportation(
                3L, 4L, "LHR",
                5L, "WEMB",
                TransportationType.BUS
        );

        Transportation flight1 = createTransportation(
                4L, 2L, "IST",
                4L, "LHR",
                TransportationType.FLIGHT
        );

        Transportation flight2 = createTransportation(
                5L, 3L, "SAW",
                4L, "LHR",
                TransportationType.FLIGHT
        );

        when(transportationRepository.findAvailableNonFlightsByOrigin(day, originId))
                .thenReturn(List.of(before1, before2));

        when(transportationRepository.findAvailableNonFlightsByDestination(day, destinationId))
                .thenReturn(List.of(after1));

        when(transportationRepository.findAvailableFlightsByOriginIdsAndDestinationIds(
                eq(day), anySet(), anySet()))
                .thenReturn(List.of(flight1, flight2));

        RouteSearchData result = routeDataLoader.load(day, originId, destinationId);

        assertEquals(2, result.beforeTransfers().size());
        assertEquals(1, result.afterTransfers().size());
        assertEquals(2, result.flights().size());

        assertTrue(result.beforeTransfers().contains(before1));
        assertTrue(result.beforeTransfers().contains(before2));
        assertTrue(result.afterTransfers().contains(after1));
        assertTrue(result.flights().contains(flight1));
        assertTrue(result.flights().contains(flight2));

        ArgumentCaptor<Set<Long>> originIdsCaptor = ArgumentCaptor.forClass(Set.class);
        ArgumentCaptor<Set<Long>> destinationIdsCaptor = ArgumentCaptor.forClass(Set.class);

        verify(transportationRepository).findAvailableFlightsByOriginIdsAndDestinationIds(
                eq(day),
                originIdsCaptor.capture(),
                destinationIdsCaptor.capture()
        );

        Set<Long> actualOriginIds = originIdsCaptor.getValue();
        Set<Long> actualDestinationIds = destinationIdsCaptor.getValue();

        assertEquals(Set.of(1L, 2L, 3L), actualOriginIds);
        assertEquals(Set.of(5L, 4L), actualDestinationIds);
    }

    @Test
    void useOnlyOriginAndDestinationWhenNoTransfersExist() {
        int day = 5;
        Long originId = 10L;
        Long destinationId = 20L;

        when(transportationRepository.findAvailableNonFlightsByOrigin(day, originId))
                .thenReturn(List.of());

        when(transportationRepository.findAvailableNonFlightsByDestination(day, destinationId))
                .thenReturn(List.of());

        when(transportationRepository.findAvailableFlightsByOriginIdsAndDestinationIds(
                eq(day), anySet(), anySet()))
                .thenReturn(List.of());

        RouteSearchData result = routeDataLoader.load(day, originId, destinationId);

        assertTrue(result.beforeTransfers().isEmpty());
        assertTrue(result.afterTransfers().isEmpty());
        assertTrue(result.flights().isEmpty());

        ArgumentCaptor<Set<Long>> originIdsCaptor = ArgumentCaptor.forClass(Set.class);
        ArgumentCaptor<Set<Long>> destinationIdsCaptor = ArgumentCaptor.forClass(Set.class);

        verify(transportationRepository).findAvailableFlightsByOriginIdsAndDestinationIds(
                eq(day),
                originIdsCaptor.capture(),
                destinationIdsCaptor.capture()
        );

        assertEquals(Set.of(originId), originIdsCaptor.getValue());
        assertEquals(Set.of(destinationId), destinationIdsCaptor.getValue());
    }

    @Test
    void notDuplicateCandidateIds() {
        int day = 5;
        Long originId = 1L;
        Long destinationId = 5L;

        Transportation before1 = createTransportation(
                1L, 1L, "CCIST",
                2L, "IST",
                TransportationType.BUS
        );

        Transportation before2 = createTransportation(
                2L, 1L, "CCIST",
                2L, "IST",
                TransportationType.UBER
        );

        Transportation after1 = createTransportation(
                3L, 4L, "LHR",
                5L, "WEMB",
                TransportationType.BUS
        );

        Transportation after2 = createTransportation(
                4L, 4L, "LHR",
                5L, "WEMB",
                TransportationType.UBER
        );

        when(transportationRepository.findAvailableNonFlightsByOrigin(day, originId))
                .thenReturn(List.of(before1, before2));

        when(transportationRepository.findAvailableNonFlightsByDestination(day, destinationId))
                .thenReturn(List.of(after1, after2));

        when(transportationRepository.findAvailableFlightsByOriginIdsAndDestinationIds(
                eq(day), anySet(), anySet()))
                .thenReturn(List.of());

        routeDataLoader.load(day, originId, destinationId);

        ArgumentCaptor<Set<Long>> originIdsCaptor = ArgumentCaptor.forClass(Set.class);
        ArgumentCaptor<Set<Long>> destinationIdsCaptor = ArgumentCaptor.forClass(Set.class);

        verify(transportationRepository).findAvailableFlightsByOriginIdsAndDestinationIds(
                eq(day),
                originIdsCaptor.capture(),
                destinationIdsCaptor.capture()
        );

        assertEquals(Set.of(1L, 2L), originIdsCaptor.getValue());
        assertEquals(Set.of(5L, 4L), destinationIdsCaptor.getValue());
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