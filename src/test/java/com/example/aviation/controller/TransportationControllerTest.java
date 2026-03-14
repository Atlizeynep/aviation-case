package com.example.aviation.controller;

import com.example.aviation.dto.TransportationRequest;
import com.example.aviation.dto.TransportationResponse;
import com.example.aviation.enums.TransportationType;
import com.example.aviation.service.TransportationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Set;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TransportationController.class)
class TransportationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TransportationService transportationService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(roles = "ADMIN")
    void createTransportation() throws Exception {

        TransportationRequest request = new TransportationRequest(
                1L,
                2L,
                TransportationType.FLIGHT,
                Set.of(1, 2, 3, 4, 5)
        );

        TransportationResponse response = new TransportationResponse(
                10L,
                1L,
                "IST",
                2L,
                "LHR",
                TransportationType.FLIGHT,
                Set.of(1, 2, 3, 4, 5)
        );

        when(transportationService.create(request)).thenReturn(response);

        mockMvc.perform(post("/api/transportations")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.originLocationId").value(1))
                .andExpect(jsonPath("$.originLocationCode").value("IST"))
                .andExpect(jsonPath("$.destinationLocationId").value(2))
                .andExpect(jsonPath("$.destinationLocationCode").value("LHR"))
                .andExpect(jsonPath("$.transportationType").value("FLIGHT"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void returnAllTransportations() throws Exception {

        TransportationResponse response = new TransportationResponse(
                1L,
                1L,
                "IST",
                2L,
                "LHR",
                TransportationType.FLIGHT,
                Set.of(1, 2, 3)
        );

        when(transportationService.getAll()).thenReturn(List.of(response));

        mockMvc.perform(get("/api/transportations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1))
                .andExpect(jsonPath("$[0].originLocationCode").value("IST"))
                .andExpect(jsonPath("$[0].destinationLocationCode").value("LHR"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void returnTransportationById() throws Exception {

        TransportationResponse response = new TransportationResponse(
                5L,
                1L,
                "IST",
                2L,
                "LHR",
                TransportationType.FLIGHT,
                Set.of(1, 2, 3)
        );

        when(transportationService.getById(5L)).thenReturn(response);

        mockMvc.perform(get("/api/transportations/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.originLocationId").value(1))
                .andExpect(jsonPath("$.destinationLocationId").value(2));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateTransportation() throws Exception {

        TransportationRequest request = new TransportationRequest(
                1L,
                2L,
                TransportationType.BUS,
                Set.of(1, 2, 3)
        );

        TransportationResponse response = new TransportationResponse(
                5L,
                1L,
                "IST",
                2L,
                "LHR",
                TransportationType.BUS,
                Set.of(1, 2, 3)
        );

        when(transportationService.update(5L, request)).thenReturn(response);

        mockMvc.perform(put("/api/transportations/5")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transportationType").value("BUS"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteTransportation() throws Exception {

        mockMvc.perform(delete("/api/transportations/5")
                        .with(csrf()))
                .andExpect(status().isNoContent());
    }
}