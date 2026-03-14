package com.example.aviation.repository;

import com.example.aviation.entity.Location;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LocationRepository extends JpaRepository<Location, Long> {
    boolean existsByLocationCode(String locationCode);
}