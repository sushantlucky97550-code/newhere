package com.bikerent.controller;

import com.bikerent.dto.ApiDtos.*;
import com.bikerent.model.BikeStatus;
import com.bikerent.model.Role;
import com.bikerent.service.AuthService;
import com.bikerent.service.BikeService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bikes")
public class BikeController {

    private final BikeService bikeService;
    private final AuthService authService;

    public BikeController(BikeService bikeService, AuthService authService) {
        this.bikeService = bikeService;
        this.authService = authService;
    }

    @GetMapping
    public ResponseEntity<List<BikeDto>> listBikes(@RequestParam(required = false) BikeStatus status) {
        return ResponseEntity.ok(bikeService.listAllBikes(status));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BikeDto> getBike(@PathVariable Long id) {
        return ResponseEntity.ok(bikeService.getBike(id));
    }

    @PostMapping
    public ResponseEntity<BikeDto> createBike(
            @RequestHeader(value = "X-Auth-Token", required = false) String token,
            @Valid @RequestBody BikeRequest request) {
        authService.requireUser(token, Role.ADMIN);
        return ResponseEntity.ok(bikeService.createBike(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BikeDto> updateBike(
            @RequestHeader(value = "X-Auth-Token", required = false) String token,
            @PathVariable Long id,
            @Valid @RequestBody BikeRequest request) {
        authService.requireUser(token, Role.ADMIN);
        return ResponseEntity.ok(bikeService.updateBike(id, request));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<BikeDto> updateBikeStatus(
            @RequestHeader(value = "X-Auth-Token", required = false) String token,
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        authService.requireUser(token, Role.ADMIN);
        BikeStatus status = BikeStatus.valueOf(body.get("status"));
        return ResponseEntity.ok(bikeService.updateBikeStatus(id, status));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBike(
            @RequestHeader(value = "X-Auth-Token", required = false) String token,
            @PathVariable Long id) {
        authService.requireUser(token, Role.ADMIN);
        bikeService.deleteBike(id);
        return ResponseEntity.noContent().build();
    }
}
