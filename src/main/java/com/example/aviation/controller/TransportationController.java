package com.example.aviation.controller;

import com.example.aviation.dto.TransportationRequest;
import com.example.aviation.dto.TransportationResponse;
import com.example.aviation.service.TransportationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transportations")
@RequiredArgsConstructor
public class TransportationController {

    private final TransportationService transportationService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransportationResponse create(@RequestBody @Valid TransportationRequest request) {
        return transportationService.create(request);
    }

    @GetMapping
    public List<TransportationResponse> getAll() {
        return transportationService.getAll();
    }

    @GetMapping("/{id}")
    public TransportationResponse getById(@PathVariable Long id) {
        return transportationService.getById(id);
    }

    @PutMapping("/{id}")
    public TransportationResponse update(@PathVariable Long id, @RequestBody @Valid TransportationRequest request) {
        return transportationService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        transportationService.delete(id);
    }
}