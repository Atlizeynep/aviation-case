package com.example.aviation.dto;

import com.example.aviation.entity.Transportation;

import java.util.List;

public record RouteSearchData(
        List<Transportation> flights,
        List<Transportation> beforeTransfers,
        List<Transportation> afterTransfers
) {
}