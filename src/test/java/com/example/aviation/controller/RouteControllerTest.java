package com.example.aviation.controller;

import com.example.aviation.dto.RouteResponse;
import com.example.aviation.dto.RouteSegmentResponse;
import com.example.aviation.enums.TransportationType;
import com.example.aviation.service.RouteService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RouteController.class)
class RouteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RouteService routeService;

    @Test
    @WithMockUser(roles = "ADMIN")
    void returnRoutesForAdmin() throws Exception {

        RouteResponse response = new RouteResponse(
                List.of(
                        new RouteSegmentResponse(1L, "CCIST", "IST", TransportationType.BUS),
                        new RouteSegmentResponse(2L, "IST", "LHR", TransportationType.FLIGHT),
                        new RouteSegmentResponse(3L, "LHR", "WEMB", TransportationType.UBER)
                )
        );

        when(routeService.findRoutes(
                1L,
                5L,
                LocalDate.of(2026, 3, 13)
        )).thenReturn(List.of(response));

        mockMvc.perform(get("/api/routes")
                        .param("originId", "1")
                        .param("destinationId", "5")
                        .param("date", "2026-03-13"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1))
                .andExpect(jsonPath("$[0].segments.size()").value(3))
                .andExpect(jsonPath("$[0].segments[0].origin").value("CCIST"))
                .andExpect(jsonPath("$[0].segments[1].destination").value("LHR"))
                .andExpect(jsonPath("$[0].segments[2].transportationType").value("UBER"));
    }

    @Test
    @WithMockUser(roles = "AGENCY")
    void returnRoutesForAgency() throws Exception {

        RouteResponse response = new RouteResponse(
                List.of(
                        new RouteSegmentResponse(10L, "IST", "LHR", TransportationType.FLIGHT)
                )
        );

        when(routeService.findRoutes(
                2L,
                4L,
                LocalDate.of(2026, 3, 13)
        )).thenReturn(List.of(response));

        mockMvc.perform(get("/api/routes")
                        .param("originId", "2")
                        .param("destinationId", "4")
                        .param("date", "2026-03-13"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1))
                .andExpect(jsonPath("$[0].segments.size()").value(1))
                .andExpect(jsonPath("$[0].segments[0].transportationType").value("FLIGHT"));
    }

    @Test
    void returnUnauthorizedWhenNoUser() throws Exception {
        mockMvc.perform(get("/api/routes")
                        .param("originId", "1")
                        .param("destinationId", "5")
                        .param("date", "2026-03-13"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "AGENCY")
    void returnBadRequestWhenParametersAreMissing() throws Exception {
        mockMvc.perform(get("/api/routes"))
                .andExpect(status().isBadRequest());
    }
}