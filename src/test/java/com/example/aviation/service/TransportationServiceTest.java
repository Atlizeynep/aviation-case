package com.example.aviation.service;

import com.example.aviation.dto.TransportationRequest;
import com.example.aviation.dto.TransportationResponse;
import com.example.aviation.entity.Location;
import com.example.aviation.entity.Transportation;
import com.example.aviation.enums.TransportationType;
import com.example.aviation.exception.BadRequestException;
import com.example.aviation.exception.NotFoundException;
import com.example.aviation.repository.TransportationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransportationServiceTest {

    @Mock
    private TransportationRepository transportationRepository;

    @Mock
    private LocationService locationService;

    @InjectMocks
    private TransportationService transportationService;

    @Test
    void createTransportation() {
        TransportationRequest request = new TransportationRequest(
                1L,
                2L,
                TransportationType.FLIGHT,
                Set.of(1, 2, 3, 4, 5)
        );

        Location origin = createLocation(1L, "IST");
        Location destination = createLocation(2L, "LHR");

        Transportation savedTransportation = Transportation.builder()
                .id(10L)
                .originLocation(origin)
                .destinationLocation(destination)
                .transportationType(TransportationType.FLIGHT)
                .operatingDays(Set.of(1, 2, 3, 4, 5))
                .build();


        when(transportationRepository.save(any(Transportation.class))).thenReturn(savedTransportation);

        TransportationResponse result = transportationService.create(request);

        assertNotNull(result);
        assertEquals(10L, result.id());
        assertEquals("IST", result.originLocationCode());
        assertEquals("LHR", result.destinationLocationCode());
        assertEquals(TransportationType.FLIGHT, result.transportationType());
    }

    @Test
    void throwExceptionWhenOriginAndDestinationAreSame() {
        TransportationRequest request = new TransportationRequest(
                1L,
                1L,
                TransportationType.FLIGHT,
                Set.of(1, 2, 3)
        );

        assertThrows(BadRequestException.class, () -> transportationService.create(request));

        verify(transportationRepository, never()).save(any());
    }

    @Test
    void throwExceptionWhenOperatingDayIsInvalid() {
        TransportationRequest request = new TransportationRequest(
                1L,
                2L,
                TransportationType.FLIGHT,
                Set.of(1, 2, 8)
        );

        assertThrows(BadRequestException.class, () -> transportationService.create(request));

        verify(transportationRepository, never()).save(any());
    }

    @Test
    void returnAllTransportations() {
        Location origin = createLocation(1L, "IST");
        Location destination = createLocation(2L, "LHR");

        Transportation transportation = Transportation.builder()
                .id(10L)
                .originLocation(origin)
                .destinationLocation(destination)
                .transportationType(TransportationType.FLIGHT)
                .operatingDays(Set.of(1, 2, 3))
                .build();

        when(transportationRepository.findAllWithLocations()).thenReturn(List.of(transportation));

        List<TransportationResponse> result = transportationService.getAll();

        assertEquals(1, result.size());
        assertEquals("IST", result.get(0).originLocationCode());
        assertEquals("LHR", result.get(0).destinationLocationCode());
    }

    @Test
    void returnTransportationById() {
        Location origin = createLocation(1L, "IST");
        Location destination = createLocation(2L, "LHR");

        Transportation transportation = Transportation.builder()
                .id(10L)
                .originLocation(origin)
                .destinationLocation(destination)
                .transportationType(TransportationType.FLIGHT)
                .operatingDays(Set.of(1, 2, 3))
                .build();

        when(transportationRepository.findById(10L)).thenReturn(Optional.of(transportation));

        TransportationResponse result = transportationService.getById(10L);

        assertEquals(10L, result.id());
        assertEquals("IST", result.originLocationCode());
        assertEquals("LHR", result.destinationLocationCode());
    }

    @Test
    void throwExceptionWhenTransportationNotFound() {
        when(transportationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> transportationService.getById(99L));
    }

    @Test
    void updateTransportation() {
        TransportationRequest request = new TransportationRequest(
                1L,
                2L,
                TransportationType.BUS,
                Set.of(1, 2, 3, 4)
        );

        Location origin = createLocation(1L, "CCIST");
        Location destination = createLocation(2L, "IST");

        Transportation existingTransportation = Transportation.builder()
                .id(10L)
                .originLocation(origin)
                .destinationLocation(destination)
                .transportationType(TransportationType.UBER)
                .operatingDays(Set.of(1, 2))
                .build();

        Transportation updatedTransportation = Transportation.builder()
                .id(10L)
                .originLocation(origin)
                .destinationLocation(destination)
                .transportationType(TransportationType.BUS)
                .operatingDays(Set.of(1, 2, 3, 4))
                .build();

        when(transportationRepository.findById(10L)).thenReturn(Optional.of(existingTransportation));
        when(transportationRepository.save(any(Transportation.class))).thenReturn(updatedTransportation);

        TransportationResponse result = transportationService.update(10L, request);

        assertEquals(TransportationType.BUS, result.transportationType());
        assertEquals(Set.of(1, 2, 3, 4), result.operatingDays());
    }

    @Test
    void deleteTransportation() {
        Location origin = createLocation(1L, "IST");
        Location destination = createLocation(2L, "LHR");

        Transportation transportation = Transportation.builder()
                .id(10L)
                .originLocation(origin)
                .destinationLocation(destination)
                .transportationType(TransportationType.FLIGHT)
                .operatingDays(Set.of(1, 2, 3))
                .build();

        when(transportationRepository.findById(10L)).thenReturn(Optional.of(transportation));

        transportationService.delete(10L);

        verify(transportationRepository).delete(transportation);
    }

    private Location createLocation(Long id, String code) {
        return Location.builder()
                .id(id)
                .name("Location")
                .country("Country")
                .city("City")
                .locationCode(code)
                .build();
    }
}