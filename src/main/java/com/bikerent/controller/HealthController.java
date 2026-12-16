package com.bikerent.controller;

import com.bikerent.repository.BikeRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/health")
public class HealthController {

    private final BikeRepository bikeRepository;

    public HealthController(BikeRepository bikeRepository) {
        this.bikeRepository = bikeRepository;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> health() {
        long bikes = bikeRepository.count();
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", "UP");
        body.put("service", "BIKERENT");
        body.put("fleetCount", bikes);
        body.put("timestamp", Instant.now().toString());
        return ResponseEntity.ok(body);
    }
}
