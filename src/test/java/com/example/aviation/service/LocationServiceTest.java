package com.example.aviation.service;

import com.example.aviation.dto.LocationRequest;
import com.example.aviation.dto.LocationResponse;
import com.example.aviation.entity.Location;
import com.example.aviation.exception.BadRequestException;
import com.example.aviation.exception.NotFoundException;
import com.example.aviation.repository.LocationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LocationServiceTest {

    @Mock
    private LocationRepository locationRepository;

    @InjectMocks
    private LocationService locationService;

    @Test
    void createLocation() {
        LocationRequest request = new LocationRequest(
                "Kadikoy",
                "Turkey",
                "Istanbul",
                "KDKY"
        );

        Location savedLocation = Location.builder()
                .id(1L)
                .name("Kadikoy")
                .country("Turkey")
                .city("Istanbul")
                .locationCode("KDKY")
                .build();

        when(locationRepository.existsByLocationCode("KDKY")).thenReturn(false);
        when(locationRepository.save(any(Location.class))).thenReturn(savedLocation);

        LocationResponse result = locationService.create(request);

        assertEquals(1L, result.id());
        assertEquals("Kadikoy", result.name());
        assertEquals("Turkey", result.country());
        assertEquals("Istanbul", result.city());
        assertEquals("KDKY", result.locationCode());
    }

    @Test
    void throwExceptionWhenLocationCodeAlreadyExists() {
        LocationRequest request = new LocationRequest(
                "Kadikoy",
                "Turkey",
                "Istanbul",
                "KDKY"
        );

        when(locationRepository.existsByLocationCode("KDKY")).thenReturn(true);

        assertThrows(BadRequestException.class, () -> locationService.create(request));

        verify(locationRepository, never()).save(any(Location.class));
    }

    @Test
    void returnAllLocations() {
        Location location1 = Location.builder()
                .id(1L)
                .name("Kadikoy")
                .country("Turkey")
                .city("Istanbul")
                .locationCode("KDKY")
                .build();

        Location location2 = Location.builder()
                .id(2L)
                .name("Besiktas")
                .country("Turkey")
                .city("Istanbul")
                .locationCode("BSKT")
                .build();

        when(locationRepository.findAll()).thenReturn(List.of(location1, location2));

        List<LocationResponse> result = locationService.getAll();

        assertEquals(2, result.size());
        assertEquals("Kadikoy", result.get(0).name());
        assertEquals("Besiktas", result.get(1).name());
    }

    @Test
    void returnLocationById() {
        Location location = Location.builder()
                .id(1L)
                .name("Kadikoy")
                .country("Turkey")
                .city("Istanbul")
                .locationCode("KDKY")
                .build();

        when(locationRepository.findById(1L)).thenReturn(Optional.of(location));

        LocationResponse result = locationService.getById(1L);

        assertEquals(1L, result.id());
        assertEquals("Kadikoy", result.name());
    }

    @Test
    void throwExceptionWhenLocationNotFound() {
        when(locationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> locationService.getById(99L));
    }



    @Test
    void deleteLocation() {
        Location location = Location.builder()
                .id(1L)
                .name("Kadikoy")
                .country("Turkey")
                .city("Istanbul")
                .locationCode("KDKY")
                .build();

        when(locationRepository.findById(1L)).thenReturn(Optional.of(location));

        locationService.delete(1L);

        verify(locationRepository).delete(location);
    }

    @Test
    void updateLocation() {
        LocationRequest request = new LocationRequest(
                "Uskudar",
                "Turkey",
                "Istanbul",
                "USKD"
        );

        Location existingLocation = Location.builder()
                .id(1L)
                .name("Kadikoy")
                .country("Turkey")
                .city("Istanbul")
                .locationCode("KDKY")
                .build();

        Location updatedLocation = Location.builder()
                .id(1L)
                .name("Uskudar")
                .country("Turkey")
                .city("Istanbul")
                .locationCode("USKD")
                .build();

        when(locationRepository.findById(1L)).thenReturn(Optional.of(existingLocation));
        when(locationRepository.save(any(Location.class))).thenReturn(updatedLocation);

        LocationResponse result = locationService.update(1L, request);

        assertEquals("Uskudar", result.name());
        assertEquals("USKD", result.locationCode());
    }
}