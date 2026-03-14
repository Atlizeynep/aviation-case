package com.example.aviation.service;

import com.example.aviation.dto.RouteSearchData;
import com.example.aviation.entity.Transportation;
import com.example.aviation.repository.TransportationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class RouteDataLoader {

    private final TransportationRepository transportationRepository;

    public RouteSearchData load(int day, Long originId, Long destinationId) {
        List<Transportation> beforeTransfers =
                transportationRepository.findAvailableNonFlightsByOrigin(day, originId);

        List<Transportation> afterTransfers =
                transportationRepository.findAvailableNonFlightsByDestination(day, destinationId);

        Set<Long> flightOriginIds = collectFlightOriginIds(originId, beforeTransfers);
        Set<Long> flightDestinationIds = collectFlightDestinationIds(destinationId, afterTransfers);

        List<Transportation> flights =
                transportationRepository.findAvailableFlightsByOriginIdsAndDestinationIds(
                        day,
                        flightOriginIds,
                        flightDestinationIds
                );

        return new RouteSearchData(flights, beforeTransfers, afterTransfers);
    }

    private Set<Long> collectFlightOriginIds(Long originId, List<Transportation> beforeTransfers) {
        Set<Long> ids = new HashSet<>();
        ids.add(originId);

        for (Transportation transfer : beforeTransfers) {
            ids.add(transfer.getDestinationLocation().getId());
        }

        return ids;
    }

    private Set<Long> collectFlightDestinationIds(Long destinationId, List<Transportation> afterTransfers) {
        Set<Long> ids = new HashSet<>();
        ids.add(destinationId);

        for (Transportation transfer : afterTransfers) {
            ids.add(transfer.getOriginLocation().getId());
        }

        return ids;
    }
}