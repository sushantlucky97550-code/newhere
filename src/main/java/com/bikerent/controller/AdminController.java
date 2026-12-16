package com.bikerent.controller;

import com.bikerent.dto.ApiDtos.*;
import com.bikerent.model.Role;
import com.bikerent.service.AdminService;
import com.bikerent.service.AuthService;
import com.bikerent.service.BookingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;
    private final BookingService bookingService;
    private final AuthService authService;

    public AdminController(AdminService adminService, BookingService bookingService, AuthService authService) {
        this.adminService = adminService;
        this.bookingService = bookingService;
        this.authService = authService;
    }

    @GetMapping("/summary")
    public ResponseEntity<AdminSummaryDto> summary(
            @RequestHeader(value = "X-Auth-Token", required = false) String token) {
        authService.requireUser(token, Role.ADMIN);
        return ResponseEntity.ok(adminService.getSummary());
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserDto>> users(
            @RequestHeader(value = "X-Auth-Token", required = false) String token) {
        authService.requireUser(token, Role.ADMIN);
        return ResponseEntity.ok(adminService.getAllUsers());
    }

    @GetMapping("/drivers")
    public ResponseEntity<List<DriverDto>> drivers(
            @RequestHeader(value = "X-Auth-Token", required = false) String token) {
        authService.requireUser(token, Role.ADMIN);
        return ResponseEntity.ok(adminService.getAllDrivers());
    }

    @GetMapping("/bookings")
    public ResponseEntity<List<BookingDto>> bookings(
            @RequestHeader(value = "X-Auth-Token", required = false) String token) {
        authService.requireUser(token, Role.ADMIN);
        return ResponseEntity.ok(adminService.getAllBookings());
    }

    @GetMapping("/pickup-requests")
    public ResponseEntity<List<PickupRequestDto>> pickupRequests(
            @RequestHeader(value = "X-Auth-Token", required = false) String token) {
        authService.requireUser(token, Role.ADMIN);
        return ResponseEntity.ok(adminService.getAllPickupRequests());
    }

    @GetMapping("/area-modifications/pending")
    public ResponseEntity<List<BookingDto>> pendingAreaModifications(
            @RequestHeader(value = "X-Auth-Token", required = false) String token) {
        authService.requireUser(token, Role.ADMIN);
        return ResponseEntity.ok(adminService.getPendingAreaModifications());
    }

    @PostMapping("/area-modifications/{bookingId}/decide")
    public ResponseEntity<BookingDto> decideAreaModification(
            @RequestHeader(value = "X-Auth-Token", required = false) String token,
            @PathVariable Long bookingId,
            @RequestBody AreaDecisionRequest request) {
        authService.requireUser(token, Role.ADMIN);
        return ResponseEntity.ok(bookingService.decideAreaModification(bookingId, request.approved()));
    }
}
