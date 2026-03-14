package com.example.aviation.service;

import com.example.aviation.dto.RouteResponse;
import com.example.aviation.dto.RouteSearchData;
import com.example.aviation.entity.Transportation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RouteServiceTest {

    @Mock
    private RouteDataLoader routeDataLoader;

    @Mock
    private RouteBuilder routeBuilder;

    @InjectMocks
    private RouteService routeService;

    @Test
    void loadDataAndBuildRoutes() {
        Long originId = 1L;
        Long destinationId = 5L;
        LocalDate date = LocalDate.of(2026, 3, 13);
        int day = 5;

        RouteSearchData data = new RouteSearchData(List.of(), List.of(), List.of());
        List<RouteResponse> expectedRoutes = List.of(mock(RouteResponse.class));

        when(routeDataLoader.load(day, originId, destinationId)).thenReturn(data);
        when(routeBuilder.build(originId, destinationId, data)).thenReturn(expectedRoutes);

        List<RouteResponse> result = routeService.findRoutes(originId, destinationId, date);

        assertEquals(1, result.size());
        verify(routeDataLoader).load(day, originId, destinationId);
        verify(routeBuilder).build(originId, destinationId, data);
    }
}