package com.example.aviation.service;

import com.example.aviation.dto.TransportationRequest;
import com.example.aviation.dto.TransportationResponse;
import com.example.aviation.entity.Location;
import com.example.aviation.entity.Transportation;
import com.example.aviation.exception.BadRequestException;
import com.example.aviation.exception.NotFoundException;
import com.example.aviation.repository.TransportationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TransportationService {

    private final TransportationRepository transportationRepository;
    private final LocationService locationService;

    public TransportationResponse create(TransportationRequest request) {
        validate(request);
        Location origin = locationService.findEntity(request.originLocationId());
        Location destination = locationService.findEntity(request.destinationLocationId());
        Transportation transportation = transportationRepository.save(Transportation.builder()
                .originLocation(origin)
                .destinationLocation(destination)
                .transportationType(request.transportationType())
                .operatingDays(request.operatingDays())
                .build());
        return toResponse(transportation);
    }

    public List<TransportationResponse> getAll() {
        return transportationRepository.findAllWithLocations().stream().map(this::toResponse).toList();
    }

    public TransportationResponse getById(Long id) {
        return toResponse(findEntity(id));
    }

    public TransportationResponse update(Long id, TransportationRequest request) {
        validate(request);
        Transportation transportation = findEntity(id);
        transportation.setOriginLocation(locationService.findEntity(request.originLocationId()));
        transportation.setDestinationLocation(locationService.findEntity(request.destinationLocationId()));
        transportation.setTransportationType(request.transportationType());
        transportation.setOperatingDays(request.operatingDays());
        return toResponse(transportationRepository.save(transportation));
    }

    public void delete(Long id) {
        transportationRepository.delete(findEntity(id));
    }

    public Transportation findEntity(Long id) {
        return transportationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Transportation not found: " + id));
    }

    private void validate(TransportationRequest request) {
        if (request.originLocationId().equals(request.destinationLocationId())) {
            throw new BadRequestException("Origin and destination cannot be the same");
        }
        boolean invalidDay = request.operatingDays().stream().anyMatch(day -> day < 1 || day > 7);
        if (invalidDay) {
            throw new BadRequestException("Operating days must be between 1 and 7");
        }
    }

    private TransportationResponse toResponse(Transportation transportation) {
        return new TransportationResponse(
                transportation.getId(),
                transportation.getOriginLocation().getId(),
                transportation.getOriginLocation().getLocationCode(),
                transportation.getDestinationLocation().getId(),
                transportation.getDestinationLocation().getLocationCode(),
                transportation.getTransportationType(),
                transportation.getOperatingDays()
        );
    }
}