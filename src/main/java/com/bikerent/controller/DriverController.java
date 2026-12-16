package com.bikerent.controller;

import com.bikerent.dto.ApiDtos.*;
import com.bikerent.model.Role;
import com.bikerent.model.User;
import com.bikerent.service.AuthService;
import com.bikerent.service.DriverService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/driver")
public class DriverController {

    private final DriverService driverService;
    private final AuthService authService;

    public DriverController(DriverService driverService, AuthService authService) {
        this.driverService = driverService;
        this.authService = authService;
    }

    @GetMapping("/profile")
    public ResponseEntity<DriverDto> profile(
            @RequestHeader(value = "X-Auth-Token", required = false) String token) {
        User driverUser = authService.requireUser(token, Role.DRIVER);
        return ResponseEntity.ok(driverService.getDriverProfile(driverUser));
    }

    @PutMapping("/location")
    public ResponseEntity<DriverDto> updateLocation(
            @RequestHeader(value = "X-Auth-Token", required = false) String token,
            @Valid @RequestBody DriverLocationUpdateRequest request) {
        User driverUser = authService.requireUser(token, Role.DRIVER);
        return ResponseEntity.ok(driverService.updateDriverLocation(driverUser, request));
    }

    @GetMapping("/pickup-requests/available")
    public ResponseEntity<List<PickupRequestDto>> availableRequests(
            @RequestHeader(value = "X-Auth-Token", required = false) String token) {
        authService.requireUser(token, Role.DRIVER);
        return ResponseEntity.ok(driverService.getAvailablePickupRequests());
    }

    @GetMapping("/pickup-requests/my")
    public ResponseEntity<List<PickupRequestDto>> myRequests(
            @RequestHeader(value = "X-Auth-Token", required = false) String token) {
        User driverUser = authService.requireUser(token, Role.DRIVER);
        return ResponseEntity.ok(driverService.getMyPickupRequests(driverUser));
    }

    @PostMapping("/pickup-requests/{id}/accept")
    public ResponseEntity<PickupRequestDto> acceptRequest(
            @RequestHeader(value = "X-Auth-Token", required = false) String token,
            @PathVariable Long id) {
        User driverUser = authService.requireUser(token, Role.DRIVER);
        return ResponseEntity.ok(driverService.acceptPickupRequest(driverUser, id));
    }

    @PostMapping("/pickup-requests/{id}/collect")
    public ResponseEntity<PickupRequestDto> collectBike(
            @RequestHeader(value = "X-Auth-Token", required = false) String token,
            @PathVariable Long id) {
        User driverUser = authService.requireUser(token, Role.DRIVER);
        return ResponseEntity.ok(driverService.collectBike(driverUser, id));
    }

    @PostMapping("/pickup-requests/{id}/deliver")
    public ResponseEntity<PickupRequestDto> deliverBike(
            @RequestHeader(value = "X-Auth-Token", required = false) String token,
            @PathVariable Long id,
            @RequestBody(required = false) DeliverBikeRequest request) {
        User driverUser = authService.requireUser(token, Role.DRIVER);
        return ResponseEntity.ok(driverService.deliverBike(driverUser, id, request));
    }
}
