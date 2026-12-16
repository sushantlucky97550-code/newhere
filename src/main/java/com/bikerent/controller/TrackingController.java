package com.bikerent.controller;

import com.bikerent.dto.ApiDtos.*;
import com.bikerent.model.Role;
import com.bikerent.service.AuthService;
import com.bikerent.service.TrackingService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tracking")
public class TrackingController {

    private final TrackingService trackingService;
    private final AuthService authService;

    public TrackingController(TrackingService trackingService, AuthService authService) {
        this.trackingService = trackingService;
        this.authService = authService;
    }

    @PostMapping("/record")
    public ResponseEntity<LocationRecordDto> recordLocation(
            @RequestHeader(value = "X-Auth-Token", required = false) String token,
            @Valid @RequestBody TrackLocationRequest request) {
        authService.requireUser(token, Role.CUSTOMER, Role.DRIVER, Role.ADMIN);
        return ResponseEntity.ok(trackingService.recordLocation(request));
    }

    @GetMapping("/booking/{bookingId}")
    public ResponseEntity<List<LocationRecordDto>> getBookingTrack(
            @RequestHeader(value = "X-Auth-Token", required = false) String token,
            @PathVariable Long bookingId) {
        authService.requireUser(token, Role.CUSTOMER, Role.ADMIN);
        return ResponseEntity.ok(trackingService.getBookingTrack(bookingId));
    }

    @GetMapping("/bike/{bikeId}")
    public ResponseEntity<List<LocationRecordDto>> getBikeTrack(
            @RequestHeader(value = "X-Auth-Token", required = false) String token,
            @PathVariable Long bikeId) {
        authService.requireUser(token, Role.CUSTOMER, Role.DRIVER, Role.ADMIN);
        return ResponseEntity.ok(trackingService.getBikeTrack(bikeId));
    }

    @GetMapping("/violations")
    public ResponseEntity<List<LocationRecordDto>> getViolations(
            @RequestHeader(value = "X-Auth-Token", required = false) String token) {
        authService.requireUser(token, Role.ADMIN);
        return ResponseEntity.ok(trackingService.getViolations());
    }
}
