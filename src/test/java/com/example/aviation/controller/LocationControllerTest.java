package com.example.aviation.controller;

import com.example.aviation.dto.LocationRequest;
import com.example.aviation.dto.LocationResponse;
import com.example.aviation.service.LocationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(LocationController.class)
class LocationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private LocationService locationService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(roles = "ADMIN")
    void createLocation() throws Exception {

        LocationRequest request = new LocationRequest(
                "Istanbul Airport",
                "Turkey",
                "Istanbul",
                "IST"
        );

        LocationResponse response = new LocationResponse(
                1L,
                "Istanbul Airport",
                "Turkey",
                "Istanbul",
                "IST"
        );

        when(locationService.create(request)).thenReturn(response);

        mockMvc.perform(post("/api/locations")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.locationCode").value("IST"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void returnAllLocations() throws Exception {

        LocationResponse response = new LocationResponse(
                1L,
                "Istanbul Airport",
                "Turkey",
                "Istanbul",
                "IST"
        );

        when(locationService.getAll()).thenReturn(List.of(response));

        mockMvc.perform(get("/api/locations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1))
                .andExpect(jsonPath("$[0].locationCode").value("IST"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void returnLocationById() throws Exception {

        LocationResponse response = new LocationResponse(
                1L,
                "Istanbul Airport",
                "Turkey",
                "Istanbul",
                "IST"
        );

        when(locationService.getById(1L)).thenReturn(response);

        mockMvc.perform(get("/api/locations/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.locationCode").value("IST"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateLocation() throws Exception {

        LocationRequest request = new LocationRequest(
                "Istanbul Airport",
                "Turkey",
                "Istanbul",
                "IST"
        );

        LocationResponse response = new LocationResponse(
                1L,
                "Istanbul Airport",
                "Turkey",
                "Istanbul",
                "IST"
        );

        when(locationService.update(1L, request)).thenReturn(response);

        mockMvc.perform(put("/api/locations/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.locationCode").value("IST"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldDeleteLocation() throws Exception {

        mockMvc.perform(delete("/api/locations/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());
    }
}