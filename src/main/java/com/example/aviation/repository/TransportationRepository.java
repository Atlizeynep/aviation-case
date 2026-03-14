package com.example.aviation.repository;

import com.example.aviation.entity.Transportation;
import com.example.aviation.enums.TransportationType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Set;

public interface TransportationRepository extends JpaRepository<Transportation, Long> {

    @Query("""
           select distinct t
           from Transportation t
           join fetch t.originLocation
           join fetch t.destinationLocation
           left join fetch t.operatingDays
           """)
    List<Transportation> findAllWithLocations();

    @Query("""
        select distinct t
        from Transportation t
        join fetch t.originLocation
        join fetch t.destinationLocation
        join t.operatingDays d
        where d = :day
          and t.transportationType <> com.example.aviation.enums.TransportationType.FLIGHT
          and t.originLocation.id = :originId
        """)
    List<Transportation> findAvailableNonFlightsByOrigin(Integer day, Long originId);


    @Query("""
        select distinct t
        from Transportation t
        join fetch t.originLocation
        join fetch t.destinationLocation
        join t.operatingDays d
        where d = :day
          and t.transportationType <> com.example.aviation.enums.TransportationType.FLIGHT
          and t.destinationLocation.id = :destinationId
        """)
    List<Transportation> findAvailableNonFlightsByDestination(Integer day, Long destinationId);

    @Query("""
        select distinct t
        from Transportation t
        join fetch t.originLocation
        join fetch t.destinationLocation
        join t.operatingDays d
        where d = :day
          and t.transportationType = com.example.aviation.enums.TransportationType.FLIGHT
          and t.originLocation.id in :originIds
          and t.destinationLocation.id in :destinationIds
        """)
    List<Transportation> findAvailableFlightsByOriginIdsAndDestinationIds(
            Integer day,
            Set<Long> originIds,
            Set<Long> destinationIds
    );
}