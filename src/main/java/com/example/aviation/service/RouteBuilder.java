package com.example.aviation.service;

import com.example.aviation.dto.RouteResponse;
import com.example.aviation.dto.RouteSearchData;
import com.example.aviation.entity.Transportation;
import com.example.aviation.mapper.RouteMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class RouteBuilder {

    private final RouteMapper routeMapper;

    public List<RouteResponse> build(Long originId,
                                     Long destinationId,
                                     RouteSearchData data) {

        Map<Long, List<Transportation>> beforeMap = groupBeforeTransfers(data.beforeTransfers());
        Map<Long, List<Transportation>> afterMap = groupAfterTransfers(data.afterTransfers());

        List<RouteResponse> routes = new ArrayList<>();
        Set<String> uniqueRouteKeys = new HashSet<>();

        for (Transportation flight : data.flights()) {
            addDirectRoute(routes, uniqueRouteKeys, flight, originId, destinationId);
            addBeforeFlightRoute(routes, uniqueRouteKeys, flight, destinationId, beforeMap);
            addAfterFlightRoute(routes, uniqueRouteKeys, flight, originId, afterMap);
            addFullRoute(routes, uniqueRouteKeys, flight, beforeMap, afterMap);
        }

        return routes;
    }

    private Map<Long, List<Transportation>> groupBeforeTransfers(List<Transportation> beforeTransfers) {
        return beforeTransfers.stream()
                .collect(Collectors.groupingBy(t -> t.getDestinationLocation().getId()));
    }

    private Map<Long, List<Transportation>> groupAfterTransfers(List<Transportation> afterTransfers) {
        return afterTransfers.stream()
                .collect(Collectors.groupingBy(t -> t.getOriginLocation().getId()));
    }

    private void addDirectRoute(List<RouteResponse> routes,
                                Set<String> uniqueRouteKeys,
                                Transportation flight,
                                Long originId,
                                Long destinationId) {

        boolean directMatch =
                flight.getOriginLocation().getId().equals(originId)
                        && flight.getDestinationLocation().getId().equals(destinationId);

        if (directMatch) {
            addRoute(routes, uniqueRouteKeys, routeMapper.toRouteResponse(flight));
        }
    }

    private void addBeforeFlightRoute(List<RouteResponse> routes,
                                      Set<String> uniqueRouteKeys,
                                      Transportation flight,
                                      Long destinationId,
                                      Map<Long, List<Transportation>> beforeMap) {

        if (!flight.getDestinationLocation().getId().equals(destinationId)) {
            return;
        }

        List<Transportation> beforeTransfers =
                beforeMap.getOrDefault(flight.getOriginLocation().getId(), List.of());

        for (Transportation beforeTransfer : beforeTransfers) {
            addRoute(routes, uniqueRouteKeys, routeMapper.toRouteResponse(beforeTransfer, flight));
        }
    }

    private void addAfterFlightRoute(List<RouteResponse> routes,
                                     Set<String> uniqueRouteKeys,
                                     Transportation flight,
                                     Long originId,
                                     Map<Long, List<Transportation>> afterMap) {

        if (!flight.getOriginLocation().getId().equals(originId)) {
            return;
        }

        List<Transportation> afterTransfers =
                afterMap.getOrDefault(flight.getDestinationLocation().getId(), List.of());

        for (Transportation afterTransfer : afterTransfers) {
            addRoute(routes, uniqueRouteKeys, routeMapper.toRouteResponse(flight, afterTransfer));
        }
    }

    private void addFullRoute(List<RouteResponse> routes,
                              Set<String> uniqueRouteKeys,
                              Transportation flight,
                              Map<Long, List<Transportation>> beforeMap,
                              Map<Long, List<Transportation>> afterMap) {

        List<Transportation> beforeTransfers =
                beforeMap.getOrDefault(flight.getOriginLocation().getId(), List.of());

        List<Transportation> afterTransfers =
                afterMap.getOrDefault(flight.getDestinationLocation().getId(), List.of());

        if (beforeTransfers.isEmpty() || afterTransfers.isEmpty()) {
            return;
        }

        for (Transportation beforeTransfer : beforeTransfers) {
            for (Transportation afterTransfer : afterTransfers) {
                RouteResponse route =
                        routeMapper.toRouteResponse(beforeTransfer, flight, afterTransfer);

                addRoute(routes, uniqueRouteKeys, route);
            }
        }
    }

    private void addRoute(List<RouteResponse> routes,
                          Set<String> uniqueRouteKeys,
                          RouteResponse route) {

        String routeKey = createRouteKey(route);

        if (uniqueRouteKeys.add(routeKey)) {
            routes.add(route);
        }
    }

    private String createRouteKey(RouteResponse route) {
        return route.segments().stream()
                .map(segment -> segment.transportationType()
                        + ":" + segment.origin()
                        + "->"
                        + segment.destination())
                .collect(Collectors.joining("|"));
    }
}