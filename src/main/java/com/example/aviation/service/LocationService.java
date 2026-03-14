package com.example.aviation.service;

import com.example.aviation.dto.LocationRequest;
import com.example.aviation.dto.LocationResponse;
import com.example.aviation.entity.Location;
import com.example.aviation.exception.BadRequestException;
import com.example.aviation.exception.NotFoundException;
import com.example.aviation.repository.LocationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LocationService {

    private final LocationRepository locationRepository;

    public LocationResponse create(LocationRequest request) {
        if (locationRepository.existsByLocationCode(request.locationCode())) {
            throw new BadRequestException("Location code already exists");
        }
        Location location = locationRepository.save(Location.builder()
                .name(request.name())
                .country(request.country())
                .city(request.city())
                .locationCode(request.locationCode())
                .build());
        return toResponse(location);
    }

    public List<LocationResponse> getAll() {
        return locationRepository.findAll().stream().map(this::toResponse).toList();
    }

    public LocationResponse getById(Long id) {
        return toResponse(findEntity(id));
    }

    public LocationResponse update(Long id, LocationRequest request) {
        Location location = findEntity(id);
        location.setName(request.name());
        location.setCountry(request.country());
        location.setCity(request.city());
        location.setLocationCode(request.locationCode());
        return toResponse(locationRepository.save(location));
    }

    public void delete(Long id) {
        locationRepository.delete(findEntity(id));
    }

    public Location findEntity(Long id) {
        return locationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Location not found: " + id));
    }
    private LocationResponse toResponse(Location location) {
        return new LocationResponse(location.getId(), location.getName(), location.getCountry(), location.getCity(), location.getLocationCode());
    }
}